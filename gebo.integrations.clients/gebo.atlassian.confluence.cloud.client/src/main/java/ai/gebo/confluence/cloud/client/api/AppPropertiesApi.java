package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.GetForgeAppProperty200Response;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultAppProperty;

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
public class AppPropertiesApi {
    private ApiClient apiClient;

    public AppPropertiesApi() {
        this(new ApiClient());
    }

    public AppPropertiesApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Deletes a Forge app property.
     * Deletes a Forge app property. This API can only be accessed using **[asApp()](https://developer.atlassian.com/platform/forge/apis-reference/fetch-api-product.requestconfluence/#method-signature)** requests from Forge.
     * <p><b>204</b> - Property deleted.
     * <p><b>400</b> - Property key longer than 127 characters
     * <p><b>401</b> - The request did not originate from the Forge app.
     * <p><b>403</b> - Returned when the request is forbidden due to one of the following: - The request attempts impersonation. Only requests made using &#x60;asApp()&#x60; are allowed. - The Forge app is not installed.
     * @param propertyKey The key of the property
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteForgeAppPropertyRequestCreation(@jakarta.annotation.Nonnull String propertyKey) throws RestClientResponseException {
        // verify the required parameter 'propertyKey' is set
        if (propertyKey == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyKey' when calling deleteForgeAppProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("propertyKey", propertyKey);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/app/properties/{propertyKey}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Deletes a Forge app property.
     * Deletes a Forge app property. This API can only be accessed using **[asApp()](https://developer.atlassian.com/platform/forge/apis-reference/fetch-api-product.requestconfluence/#method-signature)** requests from Forge.
     * <p><b>204</b> - Property deleted.
     * <p><b>400</b> - Property key longer than 127 characters
     * <p><b>401</b> - The request did not originate from the Forge app.
     * <p><b>403</b> - Returned when the request is forbidden due to one of the following: - The request attempts impersonation. Only requests made using &#x60;asApp()&#x60; are allowed. - The Forge app is not installed.
     * @param propertyKey The key of the property
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteForgeAppProperty(@jakarta.annotation.Nonnull String propertyKey) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteForgeAppPropertyRequestCreation(propertyKey).body(localVarReturnType);
    }

    /**
     * Deletes a Forge app property.
     * Deletes a Forge app property. This API can only be accessed using **[asApp()](https://developer.atlassian.com/platform/forge/apis-reference/fetch-api-product.requestconfluence/#method-signature)** requests from Forge.
     * <p><b>204</b> - Property deleted.
     * <p><b>400</b> - Property key longer than 127 characters
     * <p><b>401</b> - The request did not originate from the Forge app.
     * <p><b>403</b> - Returned when the request is forbidden due to one of the following: - The request attempts impersonation. Only requests made using &#x60;asApp()&#x60; are allowed. - The Forge app is not installed.
     * @param propertyKey The key of the property
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteForgeAppPropertyWithHttpInfo(@jakarta.annotation.Nonnull String propertyKey) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteForgeAppPropertyRequestCreation(propertyKey).toEntity(localVarReturnType);
    }

    /**
     * Deletes a Forge app property.
     * Deletes a Forge app property. This API can only be accessed using **[asApp()](https://developer.atlassian.com/platform/forge/apis-reference/fetch-api-product.requestconfluence/#method-signature)** requests from Forge.
     * <p><b>204</b> - Property deleted.
     * <p><b>400</b> - Property key longer than 127 characters
     * <p><b>401</b> - The request did not originate from the Forge app.
     * <p><b>403</b> - Returned when the request is forbidden due to one of the following: - The request attempts impersonation. Only requests made using &#x60;asApp()&#x60; are allowed. - The Forge app is not installed.
     * @param propertyKey The key of the property
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteForgeAppPropertyWithResponseSpec(@jakarta.annotation.Nonnull String propertyKey) throws RestClientResponseException {
        return deleteForgeAppPropertyRequestCreation(propertyKey);
    }

    /**
     * Get Forge app properties.
     * Gets Forge app properties. This API can only be accessed using **[asApp()](https://developer.atlassian.com/platform/forge/apis-reference/fetch-api-product.requestconfluence/#method-signature)** requests from Forge.
     * <p><b>200</b> - Forge app properties returned on success.
     * <p><b>401</b> - The request did not originate from the Forge app.
     * <p><b>403</b> - Returned when the request is forbidden due to one of the following: - The request attempts impersonation. Only requests made using &#x60;asApp()&#x60; are allowed. - The Forge app is not installed.
     * @param cursor Used for pagination, this opaque cursor represents the last returned property key. It will be included in the response body as the next link. Use this key to request the next set of results.
     * @param limit Maximum number of app properties per result to return. If more results exist, use the last returned property key from the Link field in the response body as a cursor to retrieve the next set of results.
     * @return MultiEntityResultAppProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getForgeAppPropertiesRequestCreation(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultAppProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/app/properties", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get Forge app properties.
     * Gets Forge app properties. This API can only be accessed using **[asApp()](https://developer.atlassian.com/platform/forge/apis-reference/fetch-api-product.requestconfluence/#method-signature)** requests from Forge.
     * <p><b>200</b> - Forge app properties returned on success.
     * <p><b>401</b> - The request did not originate from the Forge app.
     * <p><b>403</b> - Returned when the request is forbidden due to one of the following: - The request attempts impersonation. Only requests made using &#x60;asApp()&#x60; are allowed. - The Forge app is not installed.
     * @param cursor Used for pagination, this opaque cursor represents the last returned property key. It will be included in the response body as the next link. Use this key to request the next set of results.
     * @param limit Maximum number of app properties per result to return. If more results exist, use the last returned property key from the Link field in the response body as a cursor to retrieve the next set of results.
     * @return MultiEntityResultAppProperty
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultAppProperty getForgeAppProperties(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAppProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getForgeAppPropertiesRequestCreation(cursor, limit).body(localVarReturnType);
    }

    /**
     * Get Forge app properties.
     * Gets Forge app properties. This API can only be accessed using **[asApp()](https://developer.atlassian.com/platform/forge/apis-reference/fetch-api-product.requestconfluence/#method-signature)** requests from Forge.
     * <p><b>200</b> - Forge app properties returned on success.
     * <p><b>401</b> - The request did not originate from the Forge app.
     * <p><b>403</b> - Returned when the request is forbidden due to one of the following: - The request attempts impersonation. Only requests made using &#x60;asApp()&#x60; are allowed. - The Forge app is not installed.
     * @param cursor Used for pagination, this opaque cursor represents the last returned property key. It will be included in the response body as the next link. Use this key to request the next set of results.
     * @param limit Maximum number of app properties per result to return. If more results exist, use the last returned property key from the Link field in the response body as a cursor to retrieve the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultAppProperty&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultAppProperty> getForgeAppPropertiesWithHttpInfo(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultAppProperty> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getForgeAppPropertiesRequestCreation(cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get Forge app properties.
     * Gets Forge app properties. This API can only be accessed using **[asApp()](https://developer.atlassian.com/platform/forge/apis-reference/fetch-api-product.requestconfluence/#method-signature)** requests from Forge.
     * <p><b>200</b> - Forge app properties returned on success.
     * <p><b>401</b> - The request did not originate from the Forge app.
     * <p><b>403</b> - Returned when the request is forbidden due to one of the following: - The request attempts impersonation. Only requests made using &#x60;asApp()&#x60; are allowed. - The Forge app is not installed.
     * @param cursor Used for pagination, this opaque cursor represents the last returned property key. It will be included in the response body as the next link. Use this key to request the next set of results.
     * @param limit Maximum number of app properties per result to return. If more results exist, use the last returned property key from the Link field in the response body as a cursor to retrieve the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getForgeAppPropertiesWithResponseSpec(@jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getForgeAppPropertiesRequestCreation(cursor, limit);
    }

    /**
     * Get a Forge app property by key.
     * Gets a Forge app property by property key. This API can only be accessed using **[asApp()](https://developer.atlassian.com/platform/forge/apis-reference/fetch-api-product.requestconfluence/#method-signature)** requests from Forge.
     * <p><b>200</b> - App property returned on success.
     * <p><b>400</b> - Property key longer than 127 characters.
     * <p><b>401</b> - The request did not originate from the Forge app.
     * <p><b>403</b> - Returned when the request is forbidden due to one of the following: - The request attempts impersonation. Only requests made using &#x60;asApp()&#x60; are allowed. - The Forge app is not installed.
     * <p><b>404</b> - App property not found.
     * @param propertyKey The key of the property
     * @return GetForgeAppProperty200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getForgeAppPropertyRequestCreation(@jakarta.annotation.Nonnull String propertyKey) throws RestClientResponseException {
        // verify the required parameter 'propertyKey' is set
        if (propertyKey == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyKey' when calling getForgeAppProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("propertyKey", propertyKey);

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

        String[] localVarAuthNames = new String[] { "oAuthDefinitions" };

        ParameterizedTypeReference<GetForgeAppProperty200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/app/properties/{propertyKey}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get a Forge app property by key.
     * Gets a Forge app property by property key. This API can only be accessed using **[asApp()](https://developer.atlassian.com/platform/forge/apis-reference/fetch-api-product.requestconfluence/#method-signature)** requests from Forge.
     * <p><b>200</b> - App property returned on success.
     * <p><b>400</b> - Property key longer than 127 characters.
     * <p><b>401</b> - The request did not originate from the Forge app.
     * <p><b>403</b> - Returned when the request is forbidden due to one of the following: - The request attempts impersonation. Only requests made using &#x60;asApp()&#x60; are allowed. - The Forge app is not installed.
     * <p><b>404</b> - App property not found.
     * @param propertyKey The key of the property
     * @return GetForgeAppProperty200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public GetForgeAppProperty200Response getForgeAppProperty(@jakarta.annotation.Nonnull String propertyKey) throws RestClientResponseException {
        ParameterizedTypeReference<GetForgeAppProperty200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getForgeAppPropertyRequestCreation(propertyKey).body(localVarReturnType);
    }

    /**
     * Get a Forge app property by key.
     * Gets a Forge app property by property key. This API can only be accessed using **[asApp()](https://developer.atlassian.com/platform/forge/apis-reference/fetch-api-product.requestconfluence/#method-signature)** requests from Forge.
     * <p><b>200</b> - App property returned on success.
     * <p><b>400</b> - Property key longer than 127 characters.
     * <p><b>401</b> - The request did not originate from the Forge app.
     * <p><b>403</b> - Returned when the request is forbidden due to one of the following: - The request attempts impersonation. Only requests made using &#x60;asApp()&#x60; are allowed. - The Forge app is not installed.
     * <p><b>404</b> - App property not found.
     * @param propertyKey The key of the property
     * @return ResponseEntity&lt;GetForgeAppProperty200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<GetForgeAppProperty200Response> getForgeAppPropertyWithHttpInfo(@jakarta.annotation.Nonnull String propertyKey) throws RestClientResponseException {
        ParameterizedTypeReference<GetForgeAppProperty200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getForgeAppPropertyRequestCreation(propertyKey).toEntity(localVarReturnType);
    }

    /**
     * Get a Forge app property by key.
     * Gets a Forge app property by property key. This API can only be accessed using **[asApp()](https://developer.atlassian.com/platform/forge/apis-reference/fetch-api-product.requestconfluence/#method-signature)** requests from Forge.
     * <p><b>200</b> - App property returned on success.
     * <p><b>400</b> - Property key longer than 127 characters.
     * <p><b>401</b> - The request did not originate from the Forge app.
     * <p><b>403</b> - Returned when the request is forbidden due to one of the following: - The request attempts impersonation. Only requests made using &#x60;asApp()&#x60; are allowed. - The Forge app is not installed.
     * <p><b>404</b> - App property not found.
     * @param propertyKey The key of the property
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getForgeAppPropertyWithResponseSpec(@jakarta.annotation.Nonnull String propertyKey) throws RestClientResponseException {
        return getForgeAppPropertyRequestCreation(propertyKey);
    }

    /**
     * Create or update a Forge app property.
     * Creates or updates a Forge app property. This API can only be accessed using **[asApp()](https://developer.atlassian.com/platform/forge/apis-reference/fetch-api-product.requestconfluence/#method-signature)** requests from Forge.
     * <p><b>200</b> - Property updated.
     * <p><b>201</b> - Property created.
     * <p><b>400</b> - Property key longer than 127 characters, or request made with invalid JSON.
     * <p><b>401</b> - The request did not originate from the Forge app.
     * <p><b>403</b> - Returned when the request is forbidden due to one of the following: - The request attempts impersonation. Only requests made using &#x60;asApp()&#x60; are allowed. - The Forge app is not installed.
     * @param propertyKey The key of the property
     * @param body The body parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec putForgeAppPropertyRequestCreation(@jakarta.annotation.Nonnull String propertyKey, @jakarta.annotation.Nonnull Object body) throws RestClientResponseException {
        // verify the required parameter 'propertyKey' is set
        if (propertyKey == null) {
            throw new RestClientResponseException("Missing the required parameter 'propertyKey' when calling putForgeAppProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new RestClientResponseException("Missing the required parameter 'body' when calling putForgeAppProperty", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("propertyKey", propertyKey);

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

        String[] localVarAuthNames = new String[] { "oAuthDefinitions" };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/app/properties/{propertyKey}", HttpMethod.PUT, pathParams, localVarQueryParams, body, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create or update a Forge app property.
     * Creates or updates a Forge app property. This API can only be accessed using **[asApp()](https://developer.atlassian.com/platform/forge/apis-reference/fetch-api-product.requestconfluence/#method-signature)** requests from Forge.
     * <p><b>200</b> - Property updated.
     * <p><b>201</b> - Property created.
     * <p><b>400</b> - Property key longer than 127 characters, or request made with invalid JSON.
     * <p><b>401</b> - The request did not originate from the Forge app.
     * <p><b>403</b> - Returned when the request is forbidden due to one of the following: - The request attempts impersonation. Only requests made using &#x60;asApp()&#x60; are allowed. - The Forge app is not installed.
     * @param propertyKey The key of the property
     * @param body The body parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void putForgeAppProperty(@jakarta.annotation.Nonnull String propertyKey, @jakarta.annotation.Nonnull Object body) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        putForgeAppPropertyRequestCreation(propertyKey, body).body(localVarReturnType);
    }

    /**
     * Create or update a Forge app property.
     * Creates or updates a Forge app property. This API can only be accessed using **[asApp()](https://developer.atlassian.com/platform/forge/apis-reference/fetch-api-product.requestconfluence/#method-signature)** requests from Forge.
     * <p><b>200</b> - Property updated.
     * <p><b>201</b> - Property created.
     * <p><b>400</b> - Property key longer than 127 characters, or request made with invalid JSON.
     * <p><b>401</b> - The request did not originate from the Forge app.
     * <p><b>403</b> - Returned when the request is forbidden due to one of the following: - The request attempts impersonation. Only requests made using &#x60;asApp()&#x60; are allowed. - The Forge app is not installed.
     * @param propertyKey The key of the property
     * @param body The body parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> putForgeAppPropertyWithHttpInfo(@jakarta.annotation.Nonnull String propertyKey, @jakarta.annotation.Nonnull Object body) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return putForgeAppPropertyRequestCreation(propertyKey, body).toEntity(localVarReturnType);
    }

    /**
     * Create or update a Forge app property.
     * Creates or updates a Forge app property. This API can only be accessed using **[asApp()](https://developer.atlassian.com/platform/forge/apis-reference/fetch-api-product.requestconfluence/#method-signature)** requests from Forge.
     * <p><b>200</b> - Property updated.
     * <p><b>201</b> - Property created.
     * <p><b>400</b> - Property key longer than 127 characters, or request made with invalid JSON.
     * <p><b>401</b> - The request did not originate from the Forge app.
     * <p><b>403</b> - Returned when the request is forbidden due to one of the following: - The request attempts impersonation. Only requests made using &#x60;asApp()&#x60; are allowed. - The Forge app is not installed.
     * @param propertyKey The key of the property
     * @param body The body parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec putForgeAppPropertyWithResponseSpec(@jakarta.annotation.Nonnull String propertyKey, @jakarta.annotation.Nonnull Object body) throws RestClientResponseException {
        return putForgeAppPropertyRequestCreation(propertyKey, body);
    }
}
