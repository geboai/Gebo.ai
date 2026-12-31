package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.CheckAccessByEmail200Response;
import ai.gebo.confluence.cloud.client.model.CheckAccessByEmailRequest;
import ai.gebo.confluence.cloud.client.model.CreateBulkUserLookupRequest;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultUser;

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
public class UserApi {
    private ApiClient apiClient;

    public UserApi() {
        this(new ApiClient());
    }

    public UserApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Check site access for a list of emails
     * Returns the list of emails from the input list that do not have access to site.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returns object with list of emails without access to site.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to check access for emails on site.
     * <p><b>503</b> - Returned if API is disabled on site
     * @param checkAccessByEmailRequest The checkAccessByEmailRequest parameter
     * @return CheckAccessByEmail200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec checkAccessByEmailRequestCreation(@jakarta.annotation.Nonnull CheckAccessByEmailRequest checkAccessByEmailRequest) throws RestClientResponseException {
        // verify the required parameter 'checkAccessByEmailRequest' is set
        if (checkAccessByEmailRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'checkAccessByEmailRequest' when calling checkAccessByEmail", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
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

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<CheckAccessByEmail200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/user/access/check-access-by-email", HttpMethod.POST, pathParams, localVarQueryParams, checkAccessByEmailRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Check site access for a list of emails
     * Returns the list of emails from the input list that do not have access to site.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returns object with list of emails without access to site.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to check access for emails on site.
     * <p><b>503</b> - Returned if API is disabled on site
     * @param checkAccessByEmailRequest The checkAccessByEmailRequest parameter
     * @return CheckAccessByEmail200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CheckAccessByEmail200Response checkAccessByEmail(@jakarta.annotation.Nonnull CheckAccessByEmailRequest checkAccessByEmailRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CheckAccessByEmail200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return checkAccessByEmailRequestCreation(checkAccessByEmailRequest).body(localVarReturnType);
    }

    /**
     * Check site access for a list of emails
     * Returns the list of emails from the input list that do not have access to site.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returns object with list of emails without access to site.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to check access for emails on site.
     * <p><b>503</b> - Returned if API is disabled on site
     * @param checkAccessByEmailRequest The checkAccessByEmailRequest parameter
     * @return ResponseEntity&lt;CheckAccessByEmail200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CheckAccessByEmail200Response> checkAccessByEmailWithHttpInfo(@jakarta.annotation.Nonnull CheckAccessByEmailRequest checkAccessByEmailRequest) throws RestClientResponseException {
        ParameterizedTypeReference<CheckAccessByEmail200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return checkAccessByEmailRequestCreation(checkAccessByEmailRequest).toEntity(localVarReturnType);
    }

    /**
     * Check site access for a list of emails
     * Returns the list of emails from the input list that do not have access to site.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returns object with list of emails without access to site.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to check access for emails on site.
     * <p><b>503</b> - Returned if API is disabled on site
     * @param checkAccessByEmailRequest The checkAccessByEmailRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec checkAccessByEmailWithResponseSpec(@jakarta.annotation.Nonnull CheckAccessByEmailRequest checkAccessByEmailRequest) throws RestClientResponseException {
        return checkAccessByEmailRequestCreation(checkAccessByEmailRequest);
    }

    /**
     * Create bulk user lookup using ids
     * Returns user details for the ids provided in the request body.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). The user must be able to view user profiles in the Confluence site.
     * <p><b>200</b> - Returned if the user info is returned for the account IDs. &#x60;results&#x60; may be empty if no account IDs were found.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>404</b> - Returned if the calling user does not have permission to use Confluence or view user profiles.
     * @param createBulkUserLookupRequest The createBulkUserLookupRequest parameter
     * @return MultiEntityResultUser
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createBulkUserLookupRequestCreation(@jakarta.annotation.Nonnull CreateBulkUserLookupRequest createBulkUserLookupRequest) throws RestClientResponseException {
        // verify the required parameter 'createBulkUserLookupRequest' is set
        if (createBulkUserLookupRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'createBulkUserLookupRequest' when calling createBulkUserLookup", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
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

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultUser> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/users-bulk", HttpMethod.POST, pathParams, localVarQueryParams, createBulkUserLookupRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create bulk user lookup using ids
     * Returns user details for the ids provided in the request body.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). The user must be able to view user profiles in the Confluence site.
     * <p><b>200</b> - Returned if the user info is returned for the account IDs. &#x60;results&#x60; may be empty if no account IDs were found.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>404</b> - Returned if the calling user does not have permission to use Confluence or view user profiles.
     * @param createBulkUserLookupRequest The createBulkUserLookupRequest parameter
     * @return MultiEntityResultUser
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultUser createBulkUserLookup(@jakarta.annotation.Nonnull CreateBulkUserLookupRequest createBulkUserLookupRequest) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultUser> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createBulkUserLookupRequestCreation(createBulkUserLookupRequest).body(localVarReturnType);
    }

    /**
     * Create bulk user lookup using ids
     * Returns user details for the ids provided in the request body.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). The user must be able to view user profiles in the Confluence site.
     * <p><b>200</b> - Returned if the user info is returned for the account IDs. &#x60;results&#x60; may be empty if no account IDs were found.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>404</b> - Returned if the calling user does not have permission to use Confluence or view user profiles.
     * @param createBulkUserLookupRequest The createBulkUserLookupRequest parameter
     * @return ResponseEntity&lt;MultiEntityResultUser&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultUser> createBulkUserLookupWithHttpInfo(@jakarta.annotation.Nonnull CreateBulkUserLookupRequest createBulkUserLookupRequest) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultUser> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createBulkUserLookupRequestCreation(createBulkUserLookupRequest).toEntity(localVarReturnType);
    }

    /**
     * Create bulk user lookup using ids
     * Returns user details for the ids provided in the request body.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). The user must be able to view user profiles in the Confluence site.
     * <p><b>200</b> - Returned if the user info is returned for the account IDs. &#x60;results&#x60; may be empty if no account IDs were found.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>404</b> - Returned if the calling user does not have permission to use Confluence or view user profiles.
     * @param createBulkUserLookupRequest The createBulkUserLookupRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createBulkUserLookupWithResponseSpec(@jakarta.annotation.Nonnull CreateBulkUserLookupRequest createBulkUserLookupRequest) throws RestClientResponseException {
        return createBulkUserLookupRequestCreation(createBulkUserLookupRequest);
    }

    /**
     * Invite a list of emails to the site
     * Invite a list of emails to the site.  Ignores all invalid emails and no action is taken for the emails that already have access to the site.  &lt;b&gt;NOTE:&lt;/b&gt; This API is asynchronous and may take some time to complete.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returns object with list of emails without access to site.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to check access for emails on site.
     * <p><b>503</b> - Returned if API is disabled on site
     * @param checkAccessByEmailRequest The checkAccessByEmailRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec inviteByEmailRequestCreation(@jakarta.annotation.Nonnull CheckAccessByEmailRequest checkAccessByEmailRequest) throws RestClientResponseException {
        // verify the required parameter 'checkAccessByEmailRequest' is set
        if (checkAccessByEmailRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'checkAccessByEmailRequest' when calling inviteByEmail", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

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
        return apiClient.invokeAPI("/user/access/invite-by-email", HttpMethod.POST, pathParams, localVarQueryParams, checkAccessByEmailRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Invite a list of emails to the site
     * Invite a list of emails to the site.  Ignores all invalid emails and no action is taken for the emails that already have access to the site.  &lt;b&gt;NOTE:&lt;/b&gt; This API is asynchronous and may take some time to complete.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returns object with list of emails without access to site.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to check access for emails on site.
     * <p><b>503</b> - Returned if API is disabled on site
     * @param checkAccessByEmailRequest The checkAccessByEmailRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void inviteByEmail(@jakarta.annotation.Nonnull CheckAccessByEmailRequest checkAccessByEmailRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        inviteByEmailRequestCreation(checkAccessByEmailRequest).body(localVarReturnType);
    }

    /**
     * Invite a list of emails to the site
     * Invite a list of emails to the site.  Ignores all invalid emails and no action is taken for the emails that already have access to the site.  &lt;b&gt;NOTE:&lt;/b&gt; This API is asynchronous and may take some time to complete.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returns object with list of emails without access to site.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to check access for emails on site.
     * <p><b>503</b> - Returned if API is disabled on site
     * @param checkAccessByEmailRequest The checkAccessByEmailRequest parameter
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> inviteByEmailWithHttpInfo(@jakarta.annotation.Nonnull CheckAccessByEmailRequest checkAccessByEmailRequest) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return inviteByEmailRequestCreation(checkAccessByEmailRequest).toEntity(localVarReturnType);
    }

    /**
     * Invite a list of emails to the site
     * Invite a list of emails to the site.  Ignores all invalid emails and no action is taken for the emails that already have access to the site.  &lt;b&gt;NOTE:&lt;/b&gt; This API is asynchronous and may take some time to complete.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission).
     * <p><b>200</b> - Returns object with list of emails without access to site.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to check access for emails on site.
     * <p><b>503</b> - Returned if API is disabled on site
     * @param checkAccessByEmailRequest The checkAccessByEmailRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec inviteByEmailWithResponseSpec(@jakarta.annotation.Nonnull CheckAccessByEmailRequest checkAccessByEmailRequest) throws RestClientResponseException {
        return inviteByEmailRequestCreation(checkAccessByEmailRequest);
    }
}
