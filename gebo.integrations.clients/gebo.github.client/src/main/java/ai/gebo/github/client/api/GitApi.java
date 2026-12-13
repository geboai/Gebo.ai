package ai.gebo.github.client.api;

import ai.gebo.github.client.invoker.ApiClient;

import ai.gebo.github.client.model.BasicError;
import ai.gebo.github.client.model.Blob;
import ai.gebo.github.client.model.GitBlobsBody;
import ai.gebo.github.client.model.GitCommit;
import ai.gebo.github.client.model.GitCommitsBody;
import ai.gebo.github.client.model.GitRef;
import ai.gebo.github.client.model.GitRefsBody;
import ai.gebo.github.client.model.GitTag;
import ai.gebo.github.client.model.GitTagsBody;
import ai.gebo.github.client.model.GitTree;
import ai.gebo.github.client.model.GitTreesBody;
import ai.gebo.github.client.model.InlineResponse4222;
import ai.gebo.github.client.model.RefsRefBody;
import ai.gebo.github.client.model.ShortBlob;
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

public class GitApi {
    private ApiClient apiClient;

     public GitApi() {
        this(new ApiClient());
    }
    public GitApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Create a blob
     * 
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * <p><b>403</b> - Forbidden
     * <p><b>422</b> - Validation failed
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ShortBlob
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/blobs#create-a-blob">Create a blob Documentation</a>
     */
    public ShortBlob gitCreateBlob(GitBlobsBody body, String owner, String repo) throws RestClientException {
        return gitCreateBlobWithHttpInfo(body, owner, repo).getBody();
    }

    /**
     * Create a blob
     * 
     * <p><b>201</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * <p><b>403</b> - Forbidden
     * <p><b>422</b> - Validation failed
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;ShortBlob&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/blobs#create-a-blob">Create a blob Documentation</a>
     */
    public ResponseEntity<ShortBlob> gitCreateBlobWithHttpInfo(GitBlobsBody body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling gitCreateBlob");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling gitCreateBlob");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling gitCreateBlob");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/git/blobs").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<ShortBlob> returnType = new ParameterizedTypeReference<ShortBlob>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a commit
     * Creates a new Git [commit object](https://git-scm.com/book/en/v2/Git-Internals-Git-Objects).  **Signature verification object**  The response will include a &#x60;verification&#x60; object that describes the result of verifying the commit&#x27;s signature. The following fields are included in the &#x60;verification&#x60; object:  | Name | Type | Description | | ---- | ---- | ----------- | | &#x60;verified&#x60; | &#x60;boolean&#x60; | Indicates whether GitHub considers the signature in this commit to be verified. | | &#x60;reason&#x60; | &#x60;string&#x60; | The reason for verified value. Possible values and their meanings are enumerated in the table below. | | &#x60;signature&#x60; | &#x60;string&#x60; | The signature that was extracted from the commit. | | &#x60;payload&#x60; | &#x60;string&#x60; | The value that was signed. | | &#x60;verified_at&#x60; | &#x60;string&#x60; | The date the signature was verified by GitHub. |  These are the possible values for &#x60;reason&#x60; in the &#x60;verification&#x60; object:  | Value | Description | | ----- | ----------- | | &#x60;expired_key&#x60; | The key that made the signature is expired. | | &#x60;not_signing_key&#x60; | The \&quot;signing\&quot; flag is not among the usage flags in the GPG key that made the signature. | | &#x60;gpgverify_error&#x60; | There was an error communicating with the signature verification service. | | &#x60;gpgverify_unavailable&#x60; | The signature verification service is currently unavailable. | | &#x60;unsigned&#x60; | The object does not include a signature. | | &#x60;unknown_signature_type&#x60; | A non-PGP signature was found in the commit. | | &#x60;no_user&#x60; | No user was associated with the &#x60;committer&#x60; email address in the commit. | | &#x60;unverified_email&#x60; | The &#x60;committer&#x60; email address in the commit was associated with a user, but the email address is not verified on their account. | | &#x60;bad_email&#x60; | The &#x60;committer&#x60; email address in the commit is not included in the identities of the PGP key that made the signature. | | &#x60;unknown_key&#x60; | The key that made the signature has not been registered with any user&#x27;s account. | | &#x60;malformed_signature&#x60; | There was an error parsing the signature. | | &#x60;invalid&#x60; | The signature could not be cryptographically verified using the key whose key-id was found in the signature. | | &#x60;valid&#x60; | None of the above errors applied, so the signature is considered to be verified. |
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return GitCommit
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/commits#create-a-commit">Create a commit Documentation</a>
     */
    public GitCommit gitCreateCommit(GitCommitsBody body, String owner, String repo) throws RestClientException {
        return gitCreateCommitWithHttpInfo(body, owner, repo).getBody();
    }

    /**
     * Create a commit
     * Creates a new Git [commit object](https://git-scm.com/book/en/v2/Git-Internals-Git-Objects).  **Signature verification object**  The response will include a &#x60;verification&#x60; object that describes the result of verifying the commit&#x27;s signature. The following fields are included in the &#x60;verification&#x60; object:  | Name | Type | Description | | ---- | ---- | ----------- | | &#x60;verified&#x60; | &#x60;boolean&#x60; | Indicates whether GitHub considers the signature in this commit to be verified. | | &#x60;reason&#x60; | &#x60;string&#x60; | The reason for verified value. Possible values and their meanings are enumerated in the table below. | | &#x60;signature&#x60; | &#x60;string&#x60; | The signature that was extracted from the commit. | | &#x60;payload&#x60; | &#x60;string&#x60; | The value that was signed. | | &#x60;verified_at&#x60; | &#x60;string&#x60; | The date the signature was verified by GitHub. |  These are the possible values for &#x60;reason&#x60; in the &#x60;verification&#x60; object:  | Value | Description | | ----- | ----------- | | &#x60;expired_key&#x60; | The key that made the signature is expired. | | &#x60;not_signing_key&#x60; | The \&quot;signing\&quot; flag is not among the usage flags in the GPG key that made the signature. | | &#x60;gpgverify_error&#x60; | There was an error communicating with the signature verification service. | | &#x60;gpgverify_unavailable&#x60; | The signature verification service is currently unavailable. | | &#x60;unsigned&#x60; | The object does not include a signature. | | &#x60;unknown_signature_type&#x60; | A non-PGP signature was found in the commit. | | &#x60;no_user&#x60; | No user was associated with the &#x60;committer&#x60; email address in the commit. | | &#x60;unverified_email&#x60; | The &#x60;committer&#x60; email address in the commit was associated with a user, but the email address is not verified on their account. | | &#x60;bad_email&#x60; | The &#x60;committer&#x60; email address in the commit is not included in the identities of the PGP key that made the signature. | | &#x60;unknown_key&#x60; | The key that made the signature has not been registered with any user&#x27;s account. | | &#x60;malformed_signature&#x60; | There was an error parsing the signature. | | &#x60;invalid&#x60; | The signature could not be cryptographically verified using the key whose key-id was found in the signature. | | &#x60;valid&#x60; | None of the above errors applied, so the signature is considered to be verified. |
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;GitCommit&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/commits#create-a-commit">Create a commit Documentation</a>
     */
    public ResponseEntity<GitCommit> gitCreateCommitWithHttpInfo(GitCommitsBody body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling gitCreateCommit");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling gitCreateCommit");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling gitCreateCommit");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/git/commits").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<GitCommit> returnType = new ParameterizedTypeReference<GitCommit>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a reference
     * Creates a reference for your repository. You are unable to create new references for empty repositories, even if the commit object ID used exists. Empty repositories are repositories without branches.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>409</b> - Conflict
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return GitRef
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/refs#create-a-reference">Create a reference Documentation</a>
     */
    public GitRef gitCreateRef(GitRefsBody body, String owner, String repo) throws RestClientException {
        return gitCreateRefWithHttpInfo(body, owner, repo).getBody();
    }

    /**
     * Create a reference
     * Creates a reference for your repository. You are unable to create new references for empty repositories, even if the commit object ID used exists. Empty repositories are repositories without branches.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>409</b> - Conflict
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;GitRef&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/refs#create-a-reference">Create a reference Documentation</a>
     */
    public ResponseEntity<GitRef> gitCreateRefWithHttpInfo(GitRefsBody body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling gitCreateRef");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling gitCreateRef");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling gitCreateRef");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/git/refs").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<GitRef> returnType = new ParameterizedTypeReference<GitRef>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a tag object
     * Note that creating a tag object does not create the reference that makes a tag in Git. If you want to create an annotated tag in Git, you have to do this call to create the tag object, and then [create](https://docs.github.com/rest/git/refs#create-a-reference) the &#x60;refs/tags/[tag]&#x60; reference. If you want to create a lightweight tag, you only have to [create](https://docs.github.com/rest/git/refs#create-a-reference) the tag reference - this call would be unnecessary.  **Signature verification object**  The response will include a &#x60;verification&#x60; object that describes the result of verifying the commit&#x27;s signature. The following fields are included in the &#x60;verification&#x60; object:  | Name | Type | Description | | ---- | ---- | ----------- | | &#x60;verified&#x60; | &#x60;boolean&#x60; | Indicates whether GitHub considers the signature in this commit to be verified. | | &#x60;reason&#x60; | &#x60;string&#x60; | The reason for verified value. Possible values and their meanings are enumerated in table below. | | &#x60;signature&#x60; | &#x60;string&#x60; | The signature that was extracted from the commit. | | &#x60;payload&#x60; | &#x60;string&#x60; | The value that was signed. | | &#x60;verified_at&#x60; | &#x60;string&#x60; | The date the signature was verified by GitHub. |  These are the possible values for &#x60;reason&#x60; in the &#x60;verification&#x60; object:  | Value | Description | | ----- | ----------- | | &#x60;expired_key&#x60; | The key that made the signature is expired. | | &#x60;not_signing_key&#x60; | The \&quot;signing\&quot; flag is not among the usage flags in the GPG key that made the signature. | | &#x60;gpgverify_error&#x60; | There was an error communicating with the signature verification service. | | &#x60;gpgverify_unavailable&#x60; | The signature verification service is currently unavailable. | | &#x60;unsigned&#x60; | The object does not include a signature. | | &#x60;unknown_signature_type&#x60; | A non-PGP signature was found in the commit. | | &#x60;no_user&#x60; | No user was associated with the &#x60;committer&#x60; email address in the commit. | | &#x60;unverified_email&#x60; | The &#x60;committer&#x60; email address in the commit was associated with a user, but the email address is not verified on their account. | | &#x60;bad_email&#x60; | The &#x60;committer&#x60; email address in the commit is not included in the identities of the PGP key that made the signature. | | &#x60;unknown_key&#x60; | The key that made the signature has not been registered with any user&#x27;s account. | | &#x60;malformed_signature&#x60; | There was an error parsing the signature. | | &#x60;invalid&#x60; | The signature could not be cryptographically verified using the key whose key-id was found in the signature. | | &#x60;valid&#x60; | None of the above errors applied, so the signature is considered to be verified. |
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>409</b> - Conflict
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return GitTag
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/tags#create-a-tag-object">Create a tag object Documentation</a>
     */
    public GitTag gitCreateTag(GitTagsBody body, String owner, String repo) throws RestClientException {
        return gitCreateTagWithHttpInfo(body, owner, repo).getBody();
    }

    /**
     * Create a tag object
     * Note that creating a tag object does not create the reference that makes a tag in Git. If you want to create an annotated tag in Git, you have to do this call to create the tag object, and then [create](https://docs.github.com/rest/git/refs#create-a-reference) the &#x60;refs/tags/[tag]&#x60; reference. If you want to create a lightweight tag, you only have to [create](https://docs.github.com/rest/git/refs#create-a-reference) the tag reference - this call would be unnecessary.  **Signature verification object**  The response will include a &#x60;verification&#x60; object that describes the result of verifying the commit&#x27;s signature. The following fields are included in the &#x60;verification&#x60; object:  | Name | Type | Description | | ---- | ---- | ----------- | | &#x60;verified&#x60; | &#x60;boolean&#x60; | Indicates whether GitHub considers the signature in this commit to be verified. | | &#x60;reason&#x60; | &#x60;string&#x60; | The reason for verified value. Possible values and their meanings are enumerated in table below. | | &#x60;signature&#x60; | &#x60;string&#x60; | The signature that was extracted from the commit. | | &#x60;payload&#x60; | &#x60;string&#x60; | The value that was signed. | | &#x60;verified_at&#x60; | &#x60;string&#x60; | The date the signature was verified by GitHub. |  These are the possible values for &#x60;reason&#x60; in the &#x60;verification&#x60; object:  | Value | Description | | ----- | ----------- | | &#x60;expired_key&#x60; | The key that made the signature is expired. | | &#x60;not_signing_key&#x60; | The \&quot;signing\&quot; flag is not among the usage flags in the GPG key that made the signature. | | &#x60;gpgverify_error&#x60; | There was an error communicating with the signature verification service. | | &#x60;gpgverify_unavailable&#x60; | The signature verification service is currently unavailable. | | &#x60;unsigned&#x60; | The object does not include a signature. | | &#x60;unknown_signature_type&#x60; | A non-PGP signature was found in the commit. | | &#x60;no_user&#x60; | No user was associated with the &#x60;committer&#x60; email address in the commit. | | &#x60;unverified_email&#x60; | The &#x60;committer&#x60; email address in the commit was associated with a user, but the email address is not verified on their account. | | &#x60;bad_email&#x60; | The &#x60;committer&#x60; email address in the commit is not included in the identities of the PGP key that made the signature. | | &#x60;unknown_key&#x60; | The key that made the signature has not been registered with any user&#x27;s account. | | &#x60;malformed_signature&#x60; | There was an error parsing the signature. | | &#x60;invalid&#x60; | The signature could not be cryptographically verified using the key whose key-id was found in the signature. | | &#x60;valid&#x60; | None of the above errors applied, so the signature is considered to be verified. |
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>409</b> - Conflict
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;GitTag&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/tags#create-a-tag-object">Create a tag object Documentation</a>
     */
    public ResponseEntity<GitTag> gitCreateTagWithHttpInfo(GitTagsBody body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling gitCreateTag");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling gitCreateTag");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling gitCreateTag");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/git/tags").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<GitTag> returnType = new ParameterizedTypeReference<GitTag>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Create a tree
     * The tree creation API accepts nested entries. If you specify both a tree and a nested path modifying that tree, this endpoint will overwrite the contents of the tree with the new path contents, and create a new tree structure.  If you use this endpoint to add, delete, or modify the file contents in a tree, you will need to commit the tree and then update a branch to point to the commit. For more information see \&quot;[Create a commit](https://docs.github.com/rest/git/commits#create-a-commit)\&quot; and \&quot;[Update a reference](https://docs.github.com/rest/git/refs#update-a-reference).\&quot;  Returns an error if you try to delete a file that does not exist.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>409</b> - Conflict
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return GitTree
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/trees#create-a-tree">Create a tree Documentation</a>
     */
    public GitTree gitCreateTree(GitTreesBody body, String owner, String repo) throws RestClientException {
        return gitCreateTreeWithHttpInfo(body, owner, repo).getBody();
    }

    /**
     * Create a tree
     * The tree creation API accepts nested entries. If you specify both a tree and a nested path modifying that tree, this endpoint will overwrite the contents of the tree with the new path contents, and create a new tree structure.  If you use this endpoint to add, delete, or modify the file contents in a tree, you will need to commit the tree and then update a branch to point to the commit. For more information see \&quot;[Create a commit](https://docs.github.com/rest/git/commits#create-a-commit)\&quot; and \&quot;[Update a reference](https://docs.github.com/rest/git/refs#update-a-reference).\&quot;  Returns an error if you try to delete a file that does not exist.
     * <p><b>201</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * <p><b>403</b> - Forbidden
     * <p><b>409</b> - Conflict
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @return ResponseEntity&lt;GitTree&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/trees#create-a-tree">Create a tree Documentation</a>
     */
    public ResponseEntity<GitTree> gitCreateTreeWithHttpInfo(GitTreesBody body, String owner, String repo) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling gitCreateTree");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling gitCreateTree");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling gitCreateTree");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/git/trees").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<GitTree> returnType = new ParameterizedTypeReference<GitTree>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.POST, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Delete a reference
     * Deletes the provided reference.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, an attempt was made to delete the default branch, or the endpoint has been spammed.
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param ref The Git reference. For more information, see \&quot;[Git References](https://git-scm.com/book/en/v2/Git-Internals-Git-References)\&quot; in the Git documentation. (required)
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/refs#delete-a-reference">Delete a reference Documentation</a>
     */
    public void gitDeleteRef(String owner, String repo, String ref) throws RestClientException {
        gitDeleteRefWithHttpInfo(owner, repo, ref);
    }

    /**
     * Delete a reference
     * Deletes the provided reference.
     * <p><b>204</b> - Response
     * <p><b>422</b> - Validation failed, an attempt was made to delete the default branch, or the endpoint has been spammed.
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param ref The Git reference. For more information, see \&quot;[Git References](https://git-scm.com/book/en/v2/Git-Internals-Git-References)\&quot; in the Git documentation. (required)
     * @return ResponseEntity&lt;Void&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/refs#delete-a-reference">Delete a reference Documentation</a>
     */
    public ResponseEntity<Void> gitDeleteRefWithHttpInfo(String owner, String repo, String ref) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling gitDeleteRef");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling gitDeleteRef");
        }
        // verify the required parameter 'ref' is set
        if (ref == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'ref' when calling gitDeleteRef");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("ref", ref);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/git/refs/{ref}").buildAndExpand(uriVariables).toUriString();
        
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
     * Get a blob
     * The &#x60;content&#x60; in the response will always be Base64 encoded.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw blob data. - **&#x60;application/vnd.github+json&#x60;**: Returns a JSON representation of the blob with &#x60;content&#x60; as a base64 encoded string. This is the default if no media type is specified.  **Note** This endpoint supports blobs up to 100 megabytes in size.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param fileSha  (required)
     * @return Blob
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/blobs#get-a-blob">Get a blob Documentation</a>
     */
    public Blob gitGetBlob(String owner, String repo, String fileSha) throws RestClientException {
        return gitGetBlobWithHttpInfo(owner, repo, fileSha).getBody();
    }

    /**
     * Get a blob
     * The &#x60;content&#x60; in the response will always be Base64 encoded.  This endpoint supports the following custom media types. For more information, see \&quot;[Media types](https://docs.github.com/rest/using-the-rest-api/getting-started-with-the-rest-api#media-types).\&quot;  - **&#x60;application/vnd.github.raw+json&#x60;**: Returns the raw blob data. - **&#x60;application/vnd.github+json&#x60;**: Returns a JSON representation of the blob with &#x60;content&#x60; as a base64 encoded string. This is the default if no media type is specified.  **Note** This endpoint supports blobs up to 100 megabytes in size.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>403</b> - Forbidden
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param fileSha  (required)
     * @return ResponseEntity&lt;Blob&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/blobs#get-a-blob">Get a blob Documentation</a>
     */
    public ResponseEntity<Blob> gitGetBlobWithHttpInfo(String owner, String repo, String fileSha) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling gitGetBlob");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling gitGetBlob");
        }
        // verify the required parameter 'fileSha' is set
        if (fileSha == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'fileSha' when calling gitGetBlob");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("file_sha", fileSha);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/git/blobs/{file_sha}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<Blob> returnType = new ParameterizedTypeReference<Blob>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a commit object
     * Gets a Git [commit object](https://git-scm.com/book/en/v2/Git-Internals-Git-Objects).  To get the contents of a commit, see \&quot;[Get a commit](/rest/commits/commits#get-a-commit).\&quot;  **Signature verification object**  The response will include a &#x60;verification&#x60; object that describes the result of verifying the commit&#x27;s signature. The following fields are included in the &#x60;verification&#x60; object:  | Name | Type | Description | | ---- | ---- | ----------- | | &#x60;verified&#x60; | &#x60;boolean&#x60; | Indicates whether GitHub considers the signature in this commit to be verified. | | &#x60;reason&#x60; | &#x60;string&#x60; | The reason for verified value. Possible values and their meanings are enumerated in the table below. | | &#x60;signature&#x60; | &#x60;string&#x60; | The signature that was extracted from the commit. | | &#x60;payload&#x60; | &#x60;string&#x60; | The value that was signed. | | &#x60;verified_at&#x60; | &#x60;string&#x60; | The date the signature was verified by GitHub. |  These are the possible values for &#x60;reason&#x60; in the &#x60;verification&#x60; object:  | Value | Description | | ----- | ----------- | | &#x60;expired_key&#x60; | The key that made the signature is expired. | | &#x60;not_signing_key&#x60; | The \&quot;signing\&quot; flag is not among the usage flags in the GPG key that made the signature. | | &#x60;gpgverify_error&#x60; | There was an error communicating with the signature verification service. | | &#x60;gpgverify_unavailable&#x60; | The signature verification service is currently unavailable. | | &#x60;unsigned&#x60; | The object does not include a signature. | | &#x60;unknown_signature_type&#x60; | A non-PGP signature was found in the commit. | | &#x60;no_user&#x60; | No user was associated with the &#x60;committer&#x60; email address in the commit. | | &#x60;unverified_email&#x60; | The &#x60;committer&#x60; email address in the commit was associated with a user, but the email address is not verified on their account. | | &#x60;bad_email&#x60; | The &#x60;committer&#x60; email address in the commit is not included in the identities of the PGP key that made the signature. | | &#x60;unknown_key&#x60; | The key that made the signature has not been registered with any user&#x27;s account. | | &#x60;malformed_signature&#x60; | There was an error parsing the signature. | | &#x60;invalid&#x60; | The signature could not be cryptographically verified using the key whose key-id was found in the signature. | | &#x60;valid&#x60; | None of the above errors applied, so the signature is considered to be verified. |
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commitSha The SHA of the commit. (required)
     * @return GitCommit
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/commits#get-a-commit-object">Get a commit object Documentation</a>
     */
    public GitCommit gitGetCommit(String owner, String repo, String commitSha) throws RestClientException {
        return gitGetCommitWithHttpInfo(owner, repo, commitSha).getBody();
    }

    /**
     * Get a commit object
     * Gets a Git [commit object](https://git-scm.com/book/en/v2/Git-Internals-Git-Objects).  To get the contents of a commit, see \&quot;[Get a commit](/rest/commits/commits#get-a-commit).\&quot;  **Signature verification object**  The response will include a &#x60;verification&#x60; object that describes the result of verifying the commit&#x27;s signature. The following fields are included in the &#x60;verification&#x60; object:  | Name | Type | Description | | ---- | ---- | ----------- | | &#x60;verified&#x60; | &#x60;boolean&#x60; | Indicates whether GitHub considers the signature in this commit to be verified. | | &#x60;reason&#x60; | &#x60;string&#x60; | The reason for verified value. Possible values and their meanings are enumerated in the table below. | | &#x60;signature&#x60; | &#x60;string&#x60; | The signature that was extracted from the commit. | | &#x60;payload&#x60; | &#x60;string&#x60; | The value that was signed. | | &#x60;verified_at&#x60; | &#x60;string&#x60; | The date the signature was verified by GitHub. |  These are the possible values for &#x60;reason&#x60; in the &#x60;verification&#x60; object:  | Value | Description | | ----- | ----------- | | &#x60;expired_key&#x60; | The key that made the signature is expired. | | &#x60;not_signing_key&#x60; | The \&quot;signing\&quot; flag is not among the usage flags in the GPG key that made the signature. | | &#x60;gpgverify_error&#x60; | There was an error communicating with the signature verification service. | | &#x60;gpgverify_unavailable&#x60; | The signature verification service is currently unavailable. | | &#x60;unsigned&#x60; | The object does not include a signature. | | &#x60;unknown_signature_type&#x60; | A non-PGP signature was found in the commit. | | &#x60;no_user&#x60; | No user was associated with the &#x60;committer&#x60; email address in the commit. | | &#x60;unverified_email&#x60; | The &#x60;committer&#x60; email address in the commit was associated with a user, but the email address is not verified on their account. | | &#x60;bad_email&#x60; | The &#x60;committer&#x60; email address in the commit is not included in the identities of the PGP key that made the signature. | | &#x60;unknown_key&#x60; | The key that made the signature has not been registered with any user&#x27;s account. | | &#x60;malformed_signature&#x60; | There was an error parsing the signature. | | &#x60;invalid&#x60; | The signature could not be cryptographically verified using the key whose key-id was found in the signature. | | &#x60;valid&#x60; | None of the above errors applied, so the signature is considered to be verified. |
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param commitSha The SHA of the commit. (required)
     * @return ResponseEntity&lt;GitCommit&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/commits#get-a-commit-object">Get a commit object Documentation</a>
     */
    public ResponseEntity<GitCommit> gitGetCommitWithHttpInfo(String owner, String repo, String commitSha) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling gitGetCommit");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling gitGetCommit");
        }
        // verify the required parameter 'commitSha' is set
        if (commitSha == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'commitSha' when calling gitGetCommit");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("commit_sha", commitSha);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/git/commits/{commit_sha}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<GitCommit> returnType = new ParameterizedTypeReference<GitCommit>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a reference
     * Returns a single reference from your Git database. The &#x60;:ref&#x60; in the URL must be formatted as &#x60;heads/&lt;branch name&gt;&#x60; for branches and &#x60;tags/&lt;tag name&gt;&#x60; for tags. If the &#x60;:ref&#x60; doesn&#x27;t match an existing ref, a &#x60;404&#x60; is returned.  &gt; [!NOTE] &gt; You need to explicitly [request a pull request](https://docs.github.com/rest/pulls/pulls#get-a-pull-request) to trigger a test merge commit, which checks the mergeability of pull requests. For more information, see \&quot;[Checking mergeability of pull requests](https://docs.github.com/rest/guides/getting-started-with-the-git-database-api#checking-mergeability-of-pull-requests)\&quot;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param ref The Git reference. For more information, see \&quot;[Git References](https://git-scm.com/book/en/v2/Git-Internals-Git-References)\&quot; in the Git documentation. (required)
     * @return GitRef
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/refs#get-a-reference">Get a reference Documentation</a>
     */
    public GitRef gitGetRef(String owner, String repo, String ref) throws RestClientException {
        return gitGetRefWithHttpInfo(owner, repo, ref).getBody();
    }

    /**
     * Get a reference
     * Returns a single reference from your Git database. The &#x60;:ref&#x60; in the URL must be formatted as &#x60;heads/&lt;branch name&gt;&#x60; for branches and &#x60;tags/&lt;tag name&gt;&#x60; for tags. If the &#x60;:ref&#x60; doesn&#x27;t match an existing ref, a &#x60;404&#x60; is returned.  &gt; [!NOTE] &gt; You need to explicitly [request a pull request](https://docs.github.com/rest/pulls/pulls#get-a-pull-request) to trigger a test merge commit, which checks the mergeability of pull requests. For more information, see \&quot;[Checking mergeability of pull requests](https://docs.github.com/rest/guides/getting-started-with-the-git-database-api#checking-mergeability-of-pull-requests)\&quot;.
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param ref The Git reference. For more information, see \&quot;[Git References](https://git-scm.com/book/en/v2/Git-Internals-Git-References)\&quot; in the Git documentation. (required)
     * @return ResponseEntity&lt;GitRef&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/refs#get-a-reference">Get a reference Documentation</a>
     */
    public ResponseEntity<GitRef> gitGetRefWithHttpInfo(String owner, String repo, String ref) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling gitGetRef");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling gitGetRef");
        }
        // verify the required parameter 'ref' is set
        if (ref == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'ref' when calling gitGetRef");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("ref", ref);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/git/ref/{ref}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<GitRef> returnType = new ParameterizedTypeReference<GitRef>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a tag
     * **Signature verification object**  The response will include a &#x60;verification&#x60; object that describes the result of verifying the commit&#x27;s signature. The following fields are included in the &#x60;verification&#x60; object:  | Name | Type | Description | | ---- | ---- | ----------- | | &#x60;verified&#x60; | &#x60;boolean&#x60; | Indicates whether GitHub considers the signature in this commit to be verified. | | &#x60;reason&#x60; | &#x60;string&#x60; | The reason for verified value. Possible values and their meanings are enumerated in table below. | | &#x60;signature&#x60; | &#x60;string&#x60; | The signature that was extracted from the commit. | | &#x60;payload&#x60; | &#x60;string&#x60; | The value that was signed. | | &#x60;verified_at&#x60; | &#x60;string&#x60; | The date the signature was verified by GitHub. |  These are the possible values for &#x60;reason&#x60; in the &#x60;verification&#x60; object:  | Value | Description | | ----- | ----------- | | &#x60;expired_key&#x60; | The key that made the signature is expired. | | &#x60;not_signing_key&#x60; | The \&quot;signing\&quot; flag is not among the usage flags in the GPG key that made the signature. | | &#x60;gpgverify_error&#x60; | There was an error communicating with the signature verification service. | | &#x60;gpgverify_unavailable&#x60; | The signature verification service is currently unavailable. | | &#x60;unsigned&#x60; | The object does not include a signature. | | &#x60;unknown_signature_type&#x60; | A non-PGP signature was found in the commit. | | &#x60;no_user&#x60; | No user was associated with the &#x60;committer&#x60; email address in the commit. | | &#x60;unverified_email&#x60; | The &#x60;committer&#x60; email address in the commit was associated with a user, but the email address is not verified on their account. | | &#x60;bad_email&#x60; | The &#x60;committer&#x60; email address in the commit is not included in the identities of the PGP key that made the signature. | | &#x60;unknown_key&#x60; | The key that made the signature has not been registered with any user&#x27;s account. | | &#x60;malformed_signature&#x60; | There was an error parsing the signature. | | &#x60;invalid&#x60; | The signature could not be cryptographically verified using the key whose key-id was found in the signature. | | &#x60;valid&#x60; | None of the above errors applied, so the signature is considered to be verified. |
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param tagSha  (required)
     * @return GitTag
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/tags#get-a-tag">Get a tag Documentation</a>
     */
    public GitTag gitGetTag(String owner, String repo, String tagSha) throws RestClientException {
        return gitGetTagWithHttpInfo(owner, repo, tagSha).getBody();
    }

    /**
     * Get a tag
     * **Signature verification object**  The response will include a &#x60;verification&#x60; object that describes the result of verifying the commit&#x27;s signature. The following fields are included in the &#x60;verification&#x60; object:  | Name | Type | Description | | ---- | ---- | ----------- | | &#x60;verified&#x60; | &#x60;boolean&#x60; | Indicates whether GitHub considers the signature in this commit to be verified. | | &#x60;reason&#x60; | &#x60;string&#x60; | The reason for verified value. Possible values and their meanings are enumerated in table below. | | &#x60;signature&#x60; | &#x60;string&#x60; | The signature that was extracted from the commit. | | &#x60;payload&#x60; | &#x60;string&#x60; | The value that was signed. | | &#x60;verified_at&#x60; | &#x60;string&#x60; | The date the signature was verified by GitHub. |  These are the possible values for &#x60;reason&#x60; in the &#x60;verification&#x60; object:  | Value | Description | | ----- | ----------- | | &#x60;expired_key&#x60; | The key that made the signature is expired. | | &#x60;not_signing_key&#x60; | The \&quot;signing\&quot; flag is not among the usage flags in the GPG key that made the signature. | | &#x60;gpgverify_error&#x60; | There was an error communicating with the signature verification service. | | &#x60;gpgverify_unavailable&#x60; | The signature verification service is currently unavailable. | | &#x60;unsigned&#x60; | The object does not include a signature. | | &#x60;unknown_signature_type&#x60; | A non-PGP signature was found in the commit. | | &#x60;no_user&#x60; | No user was associated with the &#x60;committer&#x60; email address in the commit. | | &#x60;unverified_email&#x60; | The &#x60;committer&#x60; email address in the commit was associated with a user, but the email address is not verified on their account. | | &#x60;bad_email&#x60; | The &#x60;committer&#x60; email address in the commit is not included in the identities of the PGP key that made the signature. | | &#x60;unknown_key&#x60; | The key that made the signature has not been registered with any user&#x27;s account. | | &#x60;malformed_signature&#x60; | There was an error parsing the signature. | | &#x60;invalid&#x60; | The signature could not be cryptographically verified using the key whose key-id was found in the signature. | | &#x60;valid&#x60; | None of the above errors applied, so the signature is considered to be verified. |
     * <p><b>200</b> - Response
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param tagSha  (required)
     * @return ResponseEntity&lt;GitTag&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/tags#get-a-tag">Get a tag Documentation</a>
     */
    public ResponseEntity<GitTag> gitGetTagWithHttpInfo(String owner, String repo, String tagSha) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling gitGetTag");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling gitGetTag");
        }
        // verify the required parameter 'tagSha' is set
        if (tagSha == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'tagSha' when calling gitGetTag");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("tag_sha", tagSha);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/git/tags/{tag_sha}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<GitTag> returnType = new ParameterizedTypeReference<GitTag>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Get a tree
     * Returns a single tree using the SHA1 value or ref name for that tree.  If &#x60;truncated&#x60; is &#x60;true&#x60; in the response then the number of items in the &#x60;tree&#x60; array exceeded our maximum limit. If you need to fetch more items, use the non-recursive method of fetching trees, and fetch one sub-tree at a time.  &gt; [!NOTE] &gt; The limit for the &#x60;tree&#x60; array is 100,000 entries with a maximum size of 7 MB when using the &#x60;recursive&#x60; parameter.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param treeSha The SHA1 value or ref (branch or tag) name of the tree. (required)
     * @param recursive Setting this parameter to any value returns the objects or subtrees referenced by the tree specified in &#x60;:tree_sha&#x60;. For example, setting &#x60;recursive&#x60; to any of the following will enable returning objects or subtrees: &#x60;0&#x60;, &#x60;1&#x60;, &#x60;\&quot;true\&quot;&#x60;, and &#x60;\&quot;false\&quot;&#x60;. Omit this parameter to prevent recursively returning objects or subtrees. (optional)
     * @return GitTree
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/trees#get-a-tree">Get a tree Documentation</a>
     */
    public GitTree gitGetTree(String owner, String repo, String treeSha, String recursive) throws RestClientException {
        return gitGetTreeWithHttpInfo(owner, repo, treeSha, recursive).getBody();
    }

    /**
     * Get a tree
     * Returns a single tree using the SHA1 value or ref name for that tree.  If &#x60;truncated&#x60; is &#x60;true&#x60; in the response then the number of items in the &#x60;tree&#x60; array exceeded our maximum limit. If you need to fetch more items, use the non-recursive method of fetching trees, and fetch one sub-tree at a time.  &gt; [!NOTE] &gt; The limit for the &#x60;tree&#x60; array is 100,000 entries with a maximum size of 7 MB when using the &#x60;recursive&#x60; parameter.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>404</b> - Resource not found
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param treeSha The SHA1 value or ref (branch or tag) name of the tree. (required)
     * @param recursive Setting this parameter to any value returns the objects or subtrees referenced by the tree specified in &#x60;:tree_sha&#x60;. For example, setting &#x60;recursive&#x60; to any of the following will enable returning objects or subtrees: &#x60;0&#x60;, &#x60;1&#x60;, &#x60;\&quot;true\&quot;&#x60;, and &#x60;\&quot;false\&quot;&#x60;. Omit this parameter to prevent recursively returning objects or subtrees. (optional)
     * @return ResponseEntity&lt;GitTree&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/trees#get-a-tree">Get a tree Documentation</a>
     */
    public ResponseEntity<GitTree> gitGetTreeWithHttpInfo(String owner, String repo, String treeSha, String recursive) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling gitGetTree");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling gitGetTree");
        }
        // verify the required parameter 'treeSha' is set
        if (treeSha == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'treeSha' when calling gitGetTree");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("tree_sha", treeSha);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/git/trees/{tree_sha}").buildAndExpand(uriVariables).toUriString();
        
        final MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<String, String>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<String, Object>();
        queryParams.putAll(apiClient.parameterToMultiValueMap(null, "recursive", recursive));

        final String[] accepts = { 
            "application/json"
         };
        final List<MediaType> accept = apiClient.selectHeaderAccept(accepts);
        final String[] contentTypes = {  };
        final MediaType contentType = apiClient.selectHeaderContentType(contentTypes);

        String[] authNames = new String[] { "key-in-header" };

        ParameterizedTypeReference<GitTree> returnType = new ParameterizedTypeReference<GitTree>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * List matching references
     * Returns an array of references from your Git database that match the supplied name. The &#x60;:ref&#x60; in the URL must be formatted as &#x60;heads/&lt;branch name&gt;&#x60; for branches and &#x60;tags/&lt;tag name&gt;&#x60; for tags. If the &#x60;:ref&#x60; doesn&#x27;t exist in the repository, but existing refs start with &#x60;:ref&#x60;, they will be returned as an array.  When you use this endpoint without providing a &#x60;:ref&#x60;, it will return an array of all the references from your Git database, including notes and stashes if they exist on the server. Anything in the namespace is returned, not just &#x60;heads&#x60; and &#x60;tags&#x60;.  &gt; [!NOTE] &gt; You need to explicitly [request a pull request](https://docs.github.com/rest/pulls/pulls#get-a-pull-request) to trigger a test merge commit, which checks the mergeability of pull requests. For more information, see \&quot;[Checking mergeability of pull requests](https://docs.github.com/rest/guides/getting-started-with-the-git-database-api#checking-mergeability-of-pull-requests)\&quot;.  If you request matching references for a branch named &#x60;feature&#x60; but the branch &#x60;feature&#x60; doesn&#x27;t exist, the response can still include other matching head refs that start with the word &#x60;feature&#x60;, such as &#x60;featureA&#x60; and &#x60;featureB&#x60;.
     * <p><b>200</b> - Response
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param ref The Git reference. For more information, see \&quot;[Git References](https://git-scm.com/book/en/v2/Git-Internals-Git-References)\&quot; in the Git documentation. (required)
     * @return List&lt;GitRef&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/refs#list-matching-references">List matching references Documentation</a>
     */
    public List<GitRef> gitListMatchingRefs(String owner, String repo, String ref) throws RestClientException {
        return gitListMatchingRefsWithHttpInfo(owner, repo, ref).getBody();
    }

    /**
     * List matching references
     * Returns an array of references from your Git database that match the supplied name. The &#x60;:ref&#x60; in the URL must be formatted as &#x60;heads/&lt;branch name&gt;&#x60; for branches and &#x60;tags/&lt;tag name&gt;&#x60; for tags. If the &#x60;:ref&#x60; doesn&#x27;t exist in the repository, but existing refs start with &#x60;:ref&#x60;, they will be returned as an array.  When you use this endpoint without providing a &#x60;:ref&#x60;, it will return an array of all the references from your Git database, including notes and stashes if they exist on the server. Anything in the namespace is returned, not just &#x60;heads&#x60; and &#x60;tags&#x60;.  &gt; [!NOTE] &gt; You need to explicitly [request a pull request](https://docs.github.com/rest/pulls/pulls#get-a-pull-request) to trigger a test merge commit, which checks the mergeability of pull requests. For more information, see \&quot;[Checking mergeability of pull requests](https://docs.github.com/rest/guides/getting-started-with-the-git-database-api#checking-mergeability-of-pull-requests)\&quot;.  If you request matching references for a branch named &#x60;feature&#x60; but the branch &#x60;feature&#x60; doesn&#x27;t exist, the response can still include other matching head refs that start with the word &#x60;feature&#x60;, such as &#x60;featureA&#x60; and &#x60;featureB&#x60;.
     * <p><b>200</b> - Response
     * <p><b>409</b> - Conflict
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param ref The Git reference. For more information, see \&quot;[Git References](https://git-scm.com/book/en/v2/Git-Internals-Git-References)\&quot; in the Git documentation. (required)
     * @return ResponseEntity&lt;List&lt;GitRef&gt;&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/refs#list-matching-references">List matching references Documentation</a>
     */
    public ResponseEntity<List<GitRef>> gitListMatchingRefsWithHttpInfo(String owner, String repo, String ref) throws RestClientException {
        Object postBody = null;
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling gitListMatchingRefs");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling gitListMatchingRefs");
        }
        // verify the required parameter 'ref' is set
        if (ref == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'ref' when calling gitListMatchingRefs");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("ref", ref);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/git/matching-refs/{ref}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<List<GitRef>> returnType = new ParameterizedTypeReference<List<GitRef>>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.GET, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
    /**
     * Update a reference
     * Updates the provided reference to point to a new SHA. For more information, see \&quot;[Git References](https://git-scm.com/book/en/v2/Git-Internals-Git-References)\&quot; in the Git documentation.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>409</b> - Conflict
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param ref The Git reference. For more information, see \&quot;[Git References](https://git-scm.com/book/en/v2/Git-Internals-Git-References)\&quot; in the Git documentation. (required)
     * @return GitRef
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/refs#update-a-reference">Update a reference Documentation</a>
     */
    public GitRef gitUpdateRef(RefsRefBody body, String owner, String repo, String ref) throws RestClientException {
        return gitUpdateRefWithHttpInfo(body, owner, repo, ref).getBody();
    }

    /**
     * Update a reference
     * Updates the provided reference to point to a new SHA. For more information, see \&quot;[Git References](https://git-scm.com/book/en/v2/Git-Internals-Git-References)\&quot; in the Git documentation.
     * <p><b>200</b> - Response
     * <p><b>422</b> - Validation failed, or the endpoint has been spammed.
     * <p><b>409</b> - Conflict
     * @param body  (required)
     * @param owner The account owner of the repository. The name is not case sensitive. (required)
     * @param repo The name of the repository without the &#x60;.git&#x60; extension. The name is not case sensitive. (required)
     * @param ref The Git reference. For more information, see \&quot;[Git References](https://git-scm.com/book/en/v2/Git-Internals-Git-References)\&quot; in the Git documentation. (required)
     * @return ResponseEntity&lt;GitRef&gt;
     * @throws RestClientException if an error occurs while attempting to invoke the API
     * API method documentation
     * @see <a href="https://docs.github.com/rest/git/refs#update-a-reference">Update a reference Documentation</a>
     */
    public ResponseEntity<GitRef> gitUpdateRefWithHttpInfo(RefsRefBody body, String owner, String repo, String ref) throws RestClientException {
        Object postBody = body;
        // verify the required parameter 'body' is set
        if (body == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'body' when calling gitUpdateRef");
        }
        // verify the required parameter 'owner' is set
        if (owner == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'owner' when calling gitUpdateRef");
        }
        // verify the required parameter 'repo' is set
        if (repo == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'repo' when calling gitUpdateRef");
        }
        // verify the required parameter 'ref' is set
        if (ref == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Missing the required parameter 'ref' when calling gitUpdateRef");
        }
        // create path and map variables
        final Map<String, Object> uriVariables = new HashMap<String, Object>();
        uriVariables.put("owner", owner);
        uriVariables.put("repo", repo);
        uriVariables.put("ref", ref);
        String localVarPath = UriComponentsBuilder.fromPath("/repos/{owner}/{repo}/git/refs/{ref}").buildAndExpand(uriVariables).toUriString();
        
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

        ParameterizedTypeReference<GitRef> returnType = new ParameterizedTypeReference<GitRef>() {};
        return apiClient.invokeAPI(localVarPath, HttpMethod.PATCH, queryParams, postBody, headerParams, formParams, accept, contentType, authNames, returnType);
    }
}
