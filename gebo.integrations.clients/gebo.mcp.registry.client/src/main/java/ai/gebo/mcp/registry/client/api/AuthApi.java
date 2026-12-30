package ai.gebo.mcp.registry.client.api;

import ai.gebo.mcp.registry.client.invoker.ApiClient;

import ai.gebo.mcp.registry.client.model.ErrorModel;
import ai.gebo.mcp.registry.client.model.GitHubOIDCTokenExchangeInputBody;
import ai.gebo.mcp.registry.client.model.GitHubTokenExchangeInputBody;
import ai.gebo.mcp.registry.client.model.OIDCTokenExchangeInputBody;
import ai.gebo.mcp.registry.client.model.SignatureTokenExchangeInput;
import ai.gebo.mcp.registry.client.model.TokenResponse;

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
public class AuthApi {
    private ApiClient apiClient;

    public AuthApi() {
        this(new ApiClient());
    }

    public AuthApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Exchange DNS signature for Registry JWT
     * Authenticate using DNS TXT record public key and signed timestamp
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param signatureTokenExchangeInput The signatureTokenExchangeInput parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec exchangeDnsTokenV0RequestCreation(@jakarta.annotation.Nonnull SignatureTokenExchangeInput signatureTokenExchangeInput) throws RestClientResponseException {
        // verify the required parameter 'signatureTokenExchangeInput' is set
        if (signatureTokenExchangeInput == null) {
            throw new RestClientResponseException("Missing the required parameter 'signatureTokenExchangeInput' when calling exchangeDnsTokenV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/auth/dns", HttpMethod.POST, pathParams, localVarQueryParams, signatureTokenExchangeInput, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Exchange DNS signature for Registry JWT
     * Authenticate using DNS TXT record public key and signed timestamp
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param signatureTokenExchangeInput The signatureTokenExchangeInput parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public TokenResponse exchangeDnsTokenV0(@jakarta.annotation.Nonnull SignatureTokenExchangeInput signatureTokenExchangeInput) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeDnsTokenV0RequestCreation(signatureTokenExchangeInput).body(localVarReturnType);
    }

    /**
     * Exchange DNS signature for Registry JWT
     * Authenticate using DNS TXT record public key and signed timestamp
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param signatureTokenExchangeInput The signatureTokenExchangeInput parameter
     * @return ResponseEntity&lt;TokenResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<TokenResponse> exchangeDnsTokenV0WithHttpInfo(@jakarta.annotation.Nonnull SignatureTokenExchangeInput signatureTokenExchangeInput) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeDnsTokenV0RequestCreation(signatureTokenExchangeInput).toEntity(localVarReturnType);
    }

    /**
     * Exchange DNS signature for Registry JWT
     * Authenticate using DNS TXT record public key and signed timestamp
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param signatureTokenExchangeInput The signatureTokenExchangeInput parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec exchangeDnsTokenV0WithResponseSpec(@jakarta.annotation.Nonnull SignatureTokenExchangeInput signatureTokenExchangeInput) throws RestClientResponseException {
        return exchangeDnsTokenV0RequestCreation(signatureTokenExchangeInput);
    }

    /**
     * Exchange DNS signature for Registry JWT
     * Authenticate using DNS TXT record public key and signed timestamp
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param signatureTokenExchangeInput The signatureTokenExchangeInput parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec exchangeDnsTokenV01RequestCreation(@jakarta.annotation.Nonnull SignatureTokenExchangeInput signatureTokenExchangeInput) throws RestClientResponseException {
        // verify the required parameter 'signatureTokenExchangeInput' is set
        if (signatureTokenExchangeInput == null) {
            throw new RestClientResponseException("Missing the required parameter 'signatureTokenExchangeInput' when calling exchangeDnsTokenV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/auth/dns", HttpMethod.POST, pathParams, localVarQueryParams, signatureTokenExchangeInput, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Exchange DNS signature for Registry JWT
     * Authenticate using DNS TXT record public key and signed timestamp
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param signatureTokenExchangeInput The signatureTokenExchangeInput parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public TokenResponse exchangeDnsTokenV01(@jakarta.annotation.Nonnull SignatureTokenExchangeInput signatureTokenExchangeInput) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeDnsTokenV01RequestCreation(signatureTokenExchangeInput).body(localVarReturnType);
    }

    /**
     * Exchange DNS signature for Registry JWT
     * Authenticate using DNS TXT record public key and signed timestamp
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param signatureTokenExchangeInput The signatureTokenExchangeInput parameter
     * @return ResponseEntity&lt;TokenResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<TokenResponse> exchangeDnsTokenV01WithHttpInfo(@jakarta.annotation.Nonnull SignatureTokenExchangeInput signatureTokenExchangeInput) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeDnsTokenV01RequestCreation(signatureTokenExchangeInput).toEntity(localVarReturnType);
    }

    /**
     * Exchange DNS signature for Registry JWT
     * Authenticate using DNS TXT record public key and signed timestamp
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param signatureTokenExchangeInput The signatureTokenExchangeInput parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec exchangeDnsTokenV01WithResponseSpec(@jakarta.annotation.Nonnull SignatureTokenExchangeInput signatureTokenExchangeInput) throws RestClientResponseException {
        return exchangeDnsTokenV01RequestCreation(signatureTokenExchangeInput);
    }

    /**
     * Exchange GitHub OIDC token for Registry JWT
     * Exchange a GitHub Actions OIDC token for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param gitHubOIDCTokenExchangeInputBody The gitHubOIDCTokenExchangeInputBody parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec exchangeGithubOidcTokenV0RequestCreation(@jakarta.annotation.Nonnull GitHubOIDCTokenExchangeInputBody gitHubOIDCTokenExchangeInputBody) throws RestClientResponseException {
        // verify the required parameter 'gitHubOIDCTokenExchangeInputBody' is set
        if (gitHubOIDCTokenExchangeInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'gitHubOIDCTokenExchangeInputBody' when calling exchangeGithubOidcTokenV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/auth/github-oidc", HttpMethod.POST, pathParams, localVarQueryParams, gitHubOIDCTokenExchangeInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Exchange GitHub OIDC token for Registry JWT
     * Exchange a GitHub Actions OIDC token for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param gitHubOIDCTokenExchangeInputBody The gitHubOIDCTokenExchangeInputBody parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public TokenResponse exchangeGithubOidcTokenV0(@jakarta.annotation.Nonnull GitHubOIDCTokenExchangeInputBody gitHubOIDCTokenExchangeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeGithubOidcTokenV0RequestCreation(gitHubOIDCTokenExchangeInputBody).body(localVarReturnType);
    }

    /**
     * Exchange GitHub OIDC token for Registry JWT
     * Exchange a GitHub Actions OIDC token for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param gitHubOIDCTokenExchangeInputBody The gitHubOIDCTokenExchangeInputBody parameter
     * @return ResponseEntity&lt;TokenResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<TokenResponse> exchangeGithubOidcTokenV0WithHttpInfo(@jakarta.annotation.Nonnull GitHubOIDCTokenExchangeInputBody gitHubOIDCTokenExchangeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeGithubOidcTokenV0RequestCreation(gitHubOIDCTokenExchangeInputBody).toEntity(localVarReturnType);
    }

    /**
     * Exchange GitHub OIDC token for Registry JWT
     * Exchange a GitHub Actions OIDC token for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param gitHubOIDCTokenExchangeInputBody The gitHubOIDCTokenExchangeInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec exchangeGithubOidcTokenV0WithResponseSpec(@jakarta.annotation.Nonnull GitHubOIDCTokenExchangeInputBody gitHubOIDCTokenExchangeInputBody) throws RestClientResponseException {
        return exchangeGithubOidcTokenV0RequestCreation(gitHubOIDCTokenExchangeInputBody);
    }

    /**
     * Exchange GitHub OIDC token for Registry JWT
     * Exchange a GitHub Actions OIDC token for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param gitHubOIDCTokenExchangeInputBody The gitHubOIDCTokenExchangeInputBody parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec exchangeGithubOidcTokenV01RequestCreation(@jakarta.annotation.Nonnull GitHubOIDCTokenExchangeInputBody gitHubOIDCTokenExchangeInputBody) throws RestClientResponseException {
        // verify the required parameter 'gitHubOIDCTokenExchangeInputBody' is set
        if (gitHubOIDCTokenExchangeInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'gitHubOIDCTokenExchangeInputBody' when calling exchangeGithubOidcTokenV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/auth/github-oidc", HttpMethod.POST, pathParams, localVarQueryParams, gitHubOIDCTokenExchangeInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Exchange GitHub OIDC token for Registry JWT
     * Exchange a GitHub Actions OIDC token for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param gitHubOIDCTokenExchangeInputBody The gitHubOIDCTokenExchangeInputBody parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public TokenResponse exchangeGithubOidcTokenV01(@jakarta.annotation.Nonnull GitHubOIDCTokenExchangeInputBody gitHubOIDCTokenExchangeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeGithubOidcTokenV01RequestCreation(gitHubOIDCTokenExchangeInputBody).body(localVarReturnType);
    }

    /**
     * Exchange GitHub OIDC token for Registry JWT
     * Exchange a GitHub Actions OIDC token for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param gitHubOIDCTokenExchangeInputBody The gitHubOIDCTokenExchangeInputBody parameter
     * @return ResponseEntity&lt;TokenResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<TokenResponse> exchangeGithubOidcTokenV01WithHttpInfo(@jakarta.annotation.Nonnull GitHubOIDCTokenExchangeInputBody gitHubOIDCTokenExchangeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeGithubOidcTokenV01RequestCreation(gitHubOIDCTokenExchangeInputBody).toEntity(localVarReturnType);
    }

    /**
     * Exchange GitHub OIDC token for Registry JWT
     * Exchange a GitHub Actions OIDC token for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param gitHubOIDCTokenExchangeInputBody The gitHubOIDCTokenExchangeInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec exchangeGithubOidcTokenV01WithResponseSpec(@jakarta.annotation.Nonnull GitHubOIDCTokenExchangeInputBody gitHubOIDCTokenExchangeInputBody) throws RestClientResponseException {
        return exchangeGithubOidcTokenV01RequestCreation(gitHubOIDCTokenExchangeInputBody);
    }

    /**
     * Exchange GitHub OAuth access token for Registry JWT
     * Exchange a GitHub OAuth access token for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param gitHubTokenExchangeInputBody The gitHubTokenExchangeInputBody parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec exchangeGithubTokenV0RequestCreation(@jakarta.annotation.Nonnull GitHubTokenExchangeInputBody gitHubTokenExchangeInputBody) throws RestClientResponseException {
        // verify the required parameter 'gitHubTokenExchangeInputBody' is set
        if (gitHubTokenExchangeInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'gitHubTokenExchangeInputBody' when calling exchangeGithubTokenV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/auth/github-at", HttpMethod.POST, pathParams, localVarQueryParams, gitHubTokenExchangeInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Exchange GitHub OAuth access token for Registry JWT
     * Exchange a GitHub OAuth access token for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param gitHubTokenExchangeInputBody The gitHubTokenExchangeInputBody parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public TokenResponse exchangeGithubTokenV0(@jakarta.annotation.Nonnull GitHubTokenExchangeInputBody gitHubTokenExchangeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeGithubTokenV0RequestCreation(gitHubTokenExchangeInputBody).body(localVarReturnType);
    }

    /**
     * Exchange GitHub OAuth access token for Registry JWT
     * Exchange a GitHub OAuth access token for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param gitHubTokenExchangeInputBody The gitHubTokenExchangeInputBody parameter
     * @return ResponseEntity&lt;TokenResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<TokenResponse> exchangeGithubTokenV0WithHttpInfo(@jakarta.annotation.Nonnull GitHubTokenExchangeInputBody gitHubTokenExchangeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeGithubTokenV0RequestCreation(gitHubTokenExchangeInputBody).toEntity(localVarReturnType);
    }

    /**
     * Exchange GitHub OAuth access token for Registry JWT
     * Exchange a GitHub OAuth access token for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param gitHubTokenExchangeInputBody The gitHubTokenExchangeInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec exchangeGithubTokenV0WithResponseSpec(@jakarta.annotation.Nonnull GitHubTokenExchangeInputBody gitHubTokenExchangeInputBody) throws RestClientResponseException {
        return exchangeGithubTokenV0RequestCreation(gitHubTokenExchangeInputBody);
    }

    /**
     * Exchange GitHub OAuth access token for Registry JWT
     * Exchange a GitHub OAuth access token for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param gitHubTokenExchangeInputBody The gitHubTokenExchangeInputBody parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec exchangeGithubTokenV01RequestCreation(@jakarta.annotation.Nonnull GitHubTokenExchangeInputBody gitHubTokenExchangeInputBody) throws RestClientResponseException {
        // verify the required parameter 'gitHubTokenExchangeInputBody' is set
        if (gitHubTokenExchangeInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'gitHubTokenExchangeInputBody' when calling exchangeGithubTokenV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/auth/github-at", HttpMethod.POST, pathParams, localVarQueryParams, gitHubTokenExchangeInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Exchange GitHub OAuth access token for Registry JWT
     * Exchange a GitHub OAuth access token for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param gitHubTokenExchangeInputBody The gitHubTokenExchangeInputBody parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public TokenResponse exchangeGithubTokenV01(@jakarta.annotation.Nonnull GitHubTokenExchangeInputBody gitHubTokenExchangeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeGithubTokenV01RequestCreation(gitHubTokenExchangeInputBody).body(localVarReturnType);
    }

    /**
     * Exchange GitHub OAuth access token for Registry JWT
     * Exchange a GitHub OAuth access token for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param gitHubTokenExchangeInputBody The gitHubTokenExchangeInputBody parameter
     * @return ResponseEntity&lt;TokenResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<TokenResponse> exchangeGithubTokenV01WithHttpInfo(@jakarta.annotation.Nonnull GitHubTokenExchangeInputBody gitHubTokenExchangeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeGithubTokenV01RequestCreation(gitHubTokenExchangeInputBody).toEntity(localVarReturnType);
    }

    /**
     * Exchange GitHub OAuth access token for Registry JWT
     * Exchange a GitHub OAuth access token for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param gitHubTokenExchangeInputBody The gitHubTokenExchangeInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec exchangeGithubTokenV01WithResponseSpec(@jakarta.annotation.Nonnull GitHubTokenExchangeInputBody gitHubTokenExchangeInputBody) throws RestClientResponseException {
        return exchangeGithubTokenV01RequestCreation(gitHubTokenExchangeInputBody);
    }

    /**
     * Exchange HTTP signature for Registry JWT
     * Authenticate using HTTP-hosted public key and signed timestamp
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param signatureTokenExchangeInput The signatureTokenExchangeInput parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec exchangeHttpTokenV0RequestCreation(@jakarta.annotation.Nonnull SignatureTokenExchangeInput signatureTokenExchangeInput) throws RestClientResponseException {
        // verify the required parameter 'signatureTokenExchangeInput' is set
        if (signatureTokenExchangeInput == null) {
            throw new RestClientResponseException("Missing the required parameter 'signatureTokenExchangeInput' when calling exchangeHttpTokenV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/auth/http", HttpMethod.POST, pathParams, localVarQueryParams, signatureTokenExchangeInput, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Exchange HTTP signature for Registry JWT
     * Authenticate using HTTP-hosted public key and signed timestamp
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param signatureTokenExchangeInput The signatureTokenExchangeInput parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public TokenResponse exchangeHttpTokenV0(@jakarta.annotation.Nonnull SignatureTokenExchangeInput signatureTokenExchangeInput) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeHttpTokenV0RequestCreation(signatureTokenExchangeInput).body(localVarReturnType);
    }

    /**
     * Exchange HTTP signature for Registry JWT
     * Authenticate using HTTP-hosted public key and signed timestamp
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param signatureTokenExchangeInput The signatureTokenExchangeInput parameter
     * @return ResponseEntity&lt;TokenResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<TokenResponse> exchangeHttpTokenV0WithHttpInfo(@jakarta.annotation.Nonnull SignatureTokenExchangeInput signatureTokenExchangeInput) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeHttpTokenV0RequestCreation(signatureTokenExchangeInput).toEntity(localVarReturnType);
    }

    /**
     * Exchange HTTP signature for Registry JWT
     * Authenticate using HTTP-hosted public key and signed timestamp
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param signatureTokenExchangeInput The signatureTokenExchangeInput parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec exchangeHttpTokenV0WithResponseSpec(@jakarta.annotation.Nonnull SignatureTokenExchangeInput signatureTokenExchangeInput) throws RestClientResponseException {
        return exchangeHttpTokenV0RequestCreation(signatureTokenExchangeInput);
    }

    /**
     * Exchange HTTP signature for Registry JWT
     * Authenticate using HTTP-hosted public key and signed timestamp
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param signatureTokenExchangeInput The signatureTokenExchangeInput parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec exchangeHttpTokenV01RequestCreation(@jakarta.annotation.Nonnull SignatureTokenExchangeInput signatureTokenExchangeInput) throws RestClientResponseException {
        // verify the required parameter 'signatureTokenExchangeInput' is set
        if (signatureTokenExchangeInput == null) {
            throw new RestClientResponseException("Missing the required parameter 'signatureTokenExchangeInput' when calling exchangeHttpTokenV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/auth/http", HttpMethod.POST, pathParams, localVarQueryParams, signatureTokenExchangeInput, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Exchange HTTP signature for Registry JWT
     * Authenticate using HTTP-hosted public key and signed timestamp
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param signatureTokenExchangeInput The signatureTokenExchangeInput parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public TokenResponse exchangeHttpTokenV01(@jakarta.annotation.Nonnull SignatureTokenExchangeInput signatureTokenExchangeInput) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeHttpTokenV01RequestCreation(signatureTokenExchangeInput).body(localVarReturnType);
    }

    /**
     * Exchange HTTP signature for Registry JWT
     * Authenticate using HTTP-hosted public key and signed timestamp
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param signatureTokenExchangeInput The signatureTokenExchangeInput parameter
     * @return ResponseEntity&lt;TokenResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<TokenResponse> exchangeHttpTokenV01WithHttpInfo(@jakarta.annotation.Nonnull SignatureTokenExchangeInput signatureTokenExchangeInput) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeHttpTokenV01RequestCreation(signatureTokenExchangeInput).toEntity(localVarReturnType);
    }

    /**
     * Exchange HTTP signature for Registry JWT
     * Authenticate using HTTP-hosted public key and signed timestamp
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param signatureTokenExchangeInput The signatureTokenExchangeInput parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec exchangeHttpTokenV01WithResponseSpec(@jakarta.annotation.Nonnull SignatureTokenExchangeInput signatureTokenExchangeInput) throws RestClientResponseException {
        return exchangeHttpTokenV01RequestCreation(signatureTokenExchangeInput);
    }

    /**
     * Exchange OIDC ID token for Registry JWT
     * Exchange an OIDC ID token from any configured provider for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param oiDCTokenExchangeInputBody The oiDCTokenExchangeInputBody parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec exchangeOidcTokenV0RequestCreation(@jakarta.annotation.Nonnull OIDCTokenExchangeInputBody oiDCTokenExchangeInputBody) throws RestClientResponseException {
        // verify the required parameter 'oiDCTokenExchangeInputBody' is set
        if (oiDCTokenExchangeInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'oiDCTokenExchangeInputBody' when calling exchangeOidcTokenV0", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0/auth/oidc", HttpMethod.POST, pathParams, localVarQueryParams, oiDCTokenExchangeInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Exchange OIDC ID token for Registry JWT
     * Exchange an OIDC ID token from any configured provider for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param oiDCTokenExchangeInputBody The oiDCTokenExchangeInputBody parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public TokenResponse exchangeOidcTokenV0(@jakarta.annotation.Nonnull OIDCTokenExchangeInputBody oiDCTokenExchangeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeOidcTokenV0RequestCreation(oiDCTokenExchangeInputBody).body(localVarReturnType);
    }

    /**
     * Exchange OIDC ID token for Registry JWT
     * Exchange an OIDC ID token from any configured provider for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param oiDCTokenExchangeInputBody The oiDCTokenExchangeInputBody parameter
     * @return ResponseEntity&lt;TokenResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<TokenResponse> exchangeOidcTokenV0WithHttpInfo(@jakarta.annotation.Nonnull OIDCTokenExchangeInputBody oiDCTokenExchangeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeOidcTokenV0RequestCreation(oiDCTokenExchangeInputBody).toEntity(localVarReturnType);
    }

    /**
     * Exchange OIDC ID token for Registry JWT
     * Exchange an OIDC ID token from any configured provider for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param oiDCTokenExchangeInputBody The oiDCTokenExchangeInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec exchangeOidcTokenV0WithResponseSpec(@jakarta.annotation.Nonnull OIDCTokenExchangeInputBody oiDCTokenExchangeInputBody) throws RestClientResponseException {
        return exchangeOidcTokenV0RequestCreation(oiDCTokenExchangeInputBody);
    }

    /**
     * Exchange OIDC ID token for Registry JWT
     * Exchange an OIDC ID token from any configured provider for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param oiDCTokenExchangeInputBody The oiDCTokenExchangeInputBody parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec exchangeOidcTokenV01RequestCreation(@jakarta.annotation.Nonnull OIDCTokenExchangeInputBody oiDCTokenExchangeInputBody) throws RestClientResponseException {
        // verify the required parameter 'oiDCTokenExchangeInputBody' is set
        if (oiDCTokenExchangeInputBody == null) {
            throw new RestClientResponseException("Missing the required parameter 'oiDCTokenExchangeInputBody' when calling exchangeOidcTokenV01", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        final String[] localVarAccepts = { 
            "application/json", "application/problem+json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] {  };

        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/v0.1/auth/oidc", HttpMethod.POST, pathParams, localVarQueryParams, oiDCTokenExchangeInputBody, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Exchange OIDC ID token for Registry JWT
     * Exchange an OIDC ID token from any configured provider for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param oiDCTokenExchangeInputBody The oiDCTokenExchangeInputBody parameter
     * @return TokenResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public TokenResponse exchangeOidcTokenV01(@jakarta.annotation.Nonnull OIDCTokenExchangeInputBody oiDCTokenExchangeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeOidcTokenV01RequestCreation(oiDCTokenExchangeInputBody).body(localVarReturnType);
    }

    /**
     * Exchange OIDC ID token for Registry JWT
     * Exchange an OIDC ID token from any configured provider for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param oiDCTokenExchangeInputBody The oiDCTokenExchangeInputBody parameter
     * @return ResponseEntity&lt;TokenResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<TokenResponse> exchangeOidcTokenV01WithHttpInfo(@jakarta.annotation.Nonnull OIDCTokenExchangeInputBody oiDCTokenExchangeInputBody) throws RestClientResponseException {
        ParameterizedTypeReference<TokenResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return exchangeOidcTokenV01RequestCreation(oiDCTokenExchangeInputBody).toEntity(localVarReturnType);
    }

    /**
     * Exchange OIDC ID token for Registry JWT
     * Exchange an OIDC ID token from any configured provider for a short-lived Registry JWT token
     * <p><b>200</b> - OK
     * <p><b>0</b> - Error
     * @param oiDCTokenExchangeInputBody The oiDCTokenExchangeInputBody parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec exchangeOidcTokenV01WithResponseSpec(@jakarta.annotation.Nonnull OIDCTokenExchangeInputBody oiDCTokenExchangeInputBody) throws RestClientResponseException {
        return exchangeOidcTokenV01RequestCreation(oiDCTokenExchangeInputBody);
    }
}
