package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.AdminKeyResponse;
import ai.gebo.confluence.cloud.client.model.EnableAdminKeyRequest;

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
public class AdminKeyApi {
    private ApiClient apiClient;

    public AdminKeyApi() {
        this(new ApiClient());
    }

    public AdminKeyApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Disable Admin Key
     * Disables admin key access for the calling user within the site.  **[Permissions](https://support.atlassian.com/user-management/docs/give-users-admin-permissions/#Centralized-user-management-content) required**: User must be an organization or site admin.
     * <p><b>204</b> - Returned if admin key access was successfully disabled for the calling user or if the user did not have an admin key in the first place.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to use admin keys or if the site is not a Confluence Cloud Premium or Enterprise instance.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec disableAdminKeyRequestCreation() throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/admin-key", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Disable Admin Key
     * Disables admin key access for the calling user within the site.  **[Permissions](https://support.atlassian.com/user-management/docs/give-users-admin-permissions/#Centralized-user-management-content) required**: User must be an organization or site admin.
     * <p><b>204</b> - Returned if admin key access was successfully disabled for the calling user or if the user did not have an admin key in the first place.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to use admin keys or if the site is not a Confluence Cloud Premium or Enterprise instance.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void disableAdminKey() throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        disableAdminKeyRequestCreation().body(localVarReturnType);
    }

    /**
     * Disable Admin Key
     * Disables admin key access for the calling user within the site.  **[Permissions](https://support.atlassian.com/user-management/docs/give-users-admin-permissions/#Centralized-user-management-content) required**: User must be an organization or site admin.
     * <p><b>204</b> - Returned if admin key access was successfully disabled for the calling user or if the user did not have an admin key in the first place.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to use admin keys or if the site is not a Confluence Cloud Premium or Enterprise instance.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> disableAdminKeyWithHttpInfo() throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return disableAdminKeyRequestCreation().toEntity(localVarReturnType);
    }

    /**
     * Disable Admin Key
     * Disables admin key access for the calling user within the site.  **[Permissions](https://support.atlassian.com/user-management/docs/give-users-admin-permissions/#Centralized-user-management-content) required**: User must be an organization or site admin.
     * <p><b>204</b> - Returned if admin key access was successfully disabled for the calling user or if the user did not have an admin key in the first place.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to use admin keys or if the site is not a Confluence Cloud Premium or Enterprise instance.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec disableAdminKeyWithResponseSpec() throws RestClientResponseException {
        return disableAdminKeyRequestCreation();
    }

    /**
     * Enable Admin Key
     * Enables admin key access for the calling user within the site. If an admin key already exists for the user, a new one will be issued with an updated expiration time.  **Note:** The &#x60;durationInMinutes&#x60; field within the request body is optional. If the request body is empty or if the &#x60;durationInMinutes&#x60; is set to 0 minutes, a new admin key will be issued to the calling user with a default duration of 10 minutes.  **[Permissions](https://support.atlassian.com/user-management/docs/give-users-admin-permissions/#Centralized-user-management-content) required**: User must be an organization or site admin.
     * <p><b>200</b> - Returned if a new admin key is successfully issued for the calling user.
     * <p><b>400</b> - Returned if the request body contains an invalid &#x60;durationInMinutes&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to use admin keys or if the site is not a Confluence Cloud Premium or Enterprise instance.
     * @param enableAdminKeyRequest The enableAdminKeyRequest parameter
     * @return AdminKeyResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec enableAdminKeyRequestCreation(@jakarta.annotation.Nullable EnableAdminKeyRequest enableAdminKeyRequest) throws RestClientResponseException {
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
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<AdminKeyResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/admin-key", HttpMethod.POST, pathParams, localVarQueryParams, enableAdminKeyRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Enable Admin Key
     * Enables admin key access for the calling user within the site. If an admin key already exists for the user, a new one will be issued with an updated expiration time.  **Note:** The &#x60;durationInMinutes&#x60; field within the request body is optional. If the request body is empty or if the &#x60;durationInMinutes&#x60; is set to 0 minutes, a new admin key will be issued to the calling user with a default duration of 10 minutes.  **[Permissions](https://support.atlassian.com/user-management/docs/give-users-admin-permissions/#Centralized-user-management-content) required**: User must be an organization or site admin.
     * <p><b>200</b> - Returned if a new admin key is successfully issued for the calling user.
     * <p><b>400</b> - Returned if the request body contains an invalid &#x60;durationInMinutes&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to use admin keys or if the site is not a Confluence Cloud Premium or Enterprise instance.
     * @param enableAdminKeyRequest The enableAdminKeyRequest parameter
     * @return AdminKeyResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public AdminKeyResponse enableAdminKey(@jakarta.annotation.Nullable EnableAdminKeyRequest enableAdminKeyRequest) throws RestClientResponseException {
        ParameterizedTypeReference<AdminKeyResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return enableAdminKeyRequestCreation(enableAdminKeyRequest).body(localVarReturnType);
    }

    /**
     * Enable Admin Key
     * Enables admin key access for the calling user within the site. If an admin key already exists for the user, a new one will be issued with an updated expiration time.  **Note:** The &#x60;durationInMinutes&#x60; field within the request body is optional. If the request body is empty or if the &#x60;durationInMinutes&#x60; is set to 0 minutes, a new admin key will be issued to the calling user with a default duration of 10 minutes.  **[Permissions](https://support.atlassian.com/user-management/docs/give-users-admin-permissions/#Centralized-user-management-content) required**: User must be an organization or site admin.
     * <p><b>200</b> - Returned if a new admin key is successfully issued for the calling user.
     * <p><b>400</b> - Returned if the request body contains an invalid &#x60;durationInMinutes&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to use admin keys or if the site is not a Confluence Cloud Premium or Enterprise instance.
     * @param enableAdminKeyRequest The enableAdminKeyRequest parameter
     * @return ResponseEntity&lt;AdminKeyResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<AdminKeyResponse> enableAdminKeyWithHttpInfo(@jakarta.annotation.Nullable EnableAdminKeyRequest enableAdminKeyRequest) throws RestClientResponseException {
        ParameterizedTypeReference<AdminKeyResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return enableAdminKeyRequestCreation(enableAdminKeyRequest).toEntity(localVarReturnType);
    }

    /**
     * Enable Admin Key
     * Enables admin key access for the calling user within the site. If an admin key already exists for the user, a new one will be issued with an updated expiration time.  **Note:** The &#x60;durationInMinutes&#x60; field within the request body is optional. If the request body is empty or if the &#x60;durationInMinutes&#x60; is set to 0 minutes, a new admin key will be issued to the calling user with a default duration of 10 minutes.  **[Permissions](https://support.atlassian.com/user-management/docs/give-users-admin-permissions/#Centralized-user-management-content) required**: User must be an organization or site admin.
     * <p><b>200</b> - Returned if a new admin key is successfully issued for the calling user.
     * <p><b>400</b> - Returned if the request body contains an invalid &#x60;durationInMinutes&#x60;.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to use admin keys or if the site is not a Confluence Cloud Premium or Enterprise instance.
     * @param enableAdminKeyRequest The enableAdminKeyRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec enableAdminKeyWithResponseSpec(@jakarta.annotation.Nullable EnableAdminKeyRequest enableAdminKeyRequest) throws RestClientResponseException {
        return enableAdminKeyRequestCreation(enableAdminKeyRequest);
    }

    /**
     * Get Admin Key
     * Returns information about the admin key if one is currently enabled for the calling user within the site.  **[Permissions](https://support.atlassian.com/user-management/docs/give-users-admin-permissions/#Centralized-user-management-content) required**: User must be an organization or site admin.
     * <p><b>200</b> - Returned if an admin key is currently enabled for the calling user.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not currently have an admin key, if the calling user does not have permission to use admin keys, or if the site is not a Confluence Cloud Premium or Enterprise instance.
     * @return AdminKeyResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getAdminKeyRequestCreation() throws RestClientResponseException {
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

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<AdminKeyResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/admin-key", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get Admin Key
     * Returns information about the admin key if one is currently enabled for the calling user within the site.  **[Permissions](https://support.atlassian.com/user-management/docs/give-users-admin-permissions/#Centralized-user-management-content) required**: User must be an organization or site admin.
     * <p><b>200</b> - Returned if an admin key is currently enabled for the calling user.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not currently have an admin key, if the calling user does not have permission to use admin keys, or if the site is not a Confluence Cloud Premium or Enterprise instance.
     * @return AdminKeyResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public AdminKeyResponse getAdminKey() throws RestClientResponseException {
        ParameterizedTypeReference<AdminKeyResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAdminKeyRequestCreation().body(localVarReturnType);
    }

    /**
     * Get Admin Key
     * Returns information about the admin key if one is currently enabled for the calling user within the site.  **[Permissions](https://support.atlassian.com/user-management/docs/give-users-admin-permissions/#Centralized-user-management-content) required**: User must be an organization or site admin.
     * <p><b>200</b> - Returned if an admin key is currently enabled for the calling user.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not currently have an admin key, if the calling user does not have permission to use admin keys, or if the site is not a Confluence Cloud Premium or Enterprise instance.
     * @return ResponseEntity&lt;AdminKeyResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<AdminKeyResponse> getAdminKeyWithHttpInfo() throws RestClientResponseException {
        ParameterizedTypeReference<AdminKeyResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getAdminKeyRequestCreation().toEntity(localVarReturnType);
    }

    /**
     * Get Admin Key
     * Returns information about the admin key if one is currently enabled for the calling user within the site.  **[Permissions](https://support.atlassian.com/user-management/docs/give-users-admin-permissions/#Centralized-user-management-content) required**: User must be an organization or site admin.
     * <p><b>200</b> - Returned if an admin key is currently enabled for the calling user.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not currently have an admin key, if the calling user does not have permission to use admin keys, or if the site is not a Confluence Cloud Premium or Enterprise instance.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getAdminKeyWithResponseSpec() throws RestClientResponseException {
        return getAdminKeyRequestCreation();
    }
}
