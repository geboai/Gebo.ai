package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.CreateDatabase200Response;
import ai.gebo.confluence.cloud.client.model.CreateDatabaseRequest;
import ai.gebo.confluence.cloud.client.model.DatabaseCreateEntriesRequest;
import ai.gebo.confluence.cloud.client.model.DatabaseEntryListResponse;
import ai.gebo.confluence.cloud.client.model.DatabaseEntrySingleResponse;
import ai.gebo.confluence.cloud.client.model.DatabaseEntryWriteResponse;
import ai.gebo.confluence.cloud.client.model.DatabaseErrorResponse;
import ai.gebo.confluence.cloud.client.model.DatabaseFieldListResponse;
import ai.gebo.confluence.cloud.client.model.DatabaseUpdateEntriesRequest;
import ai.gebo.confluence.cloud.client.model.DatabaseViewListResponse;
import java.time.OffsetDateTime;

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
public class DatabaseApi {
    private ApiClient apiClient;

    public DatabaseApi() {
        this(new ApiClient());
    }

    public DatabaseApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Create database
     * Creates a database in the space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a database in the space.
     * <p><b>200</b> - Returned if the database was successfully created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a database in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createDatabaseRequest The createDatabaseRequest parameter
     * @param _private The database will be private. Only the user who creates this database will have permission to view and edit one.
     * @return CreateDatabase200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createDatabaseRequestCreation(@jakarta.annotation.Nonnull CreateDatabaseRequest createDatabaseRequest, @jakarta.annotation.Nullable Boolean _private) throws RestClientResponseException {
        // verify the required parameter 'createDatabaseRequest' is set
        if (createDatabaseRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'createDatabaseRequest' when calling createDatabase", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "private", _private));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<CreateDatabase200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases", HttpMethod.POST, pathParams, localVarQueryParams, createDatabaseRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create database
     * Creates a database in the space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a database in the space.
     * <p><b>200</b> - Returned if the database was successfully created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a database in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createDatabaseRequest The createDatabaseRequest parameter
     * @param _private The database will be private. Only the user who creates this database will have permission to view and edit one.
     * @return CreateDatabase200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateDatabase200Response createDatabase(@jakarta.annotation.Nonnull CreateDatabaseRequest createDatabaseRequest, @jakarta.annotation.Nullable Boolean _private) throws RestClientResponseException {
        ParameterizedTypeReference<CreateDatabase200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createDatabaseRequestCreation(createDatabaseRequest, _private).body(localVarReturnType);
    }

    /**
     * Create database
     * Creates a database in the space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a database in the space.
     * <p><b>200</b> - Returned if the database was successfully created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a database in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createDatabaseRequest The createDatabaseRequest parameter
     * @param _private The database will be private. Only the user who creates this database will have permission to view and edit one.
     * @return ResponseEntity&lt;CreateDatabase200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateDatabase200Response> createDatabaseWithHttpInfo(@jakarta.annotation.Nonnull CreateDatabaseRequest createDatabaseRequest, @jakarta.annotation.Nullable Boolean _private) throws RestClientResponseException {
        ParameterizedTypeReference<CreateDatabase200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createDatabaseRequestCreation(createDatabaseRequest, _private).toEntity(localVarReturnType);
    }

    /**
     * Create database
     * Creates a database in the space.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the corresponding space. Permission to create a database in the space.
     * <p><b>200</b> - Returned if the database was successfully created.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The space does not exist - The user does not have permissions to view the space - The user does not have the needed permissions to create a database in the provided space
     * <p><b>413</b> - Returned if the request is too large in size (over 5 MB).
     * @param createDatabaseRequest The createDatabaseRequest parameter
     * @param _private The database will be private. Only the user who creates this database will have permission to view and edit one.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createDatabaseWithResponseSpec(@jakarta.annotation.Nonnull CreateDatabaseRequest createDatabaseRequest, @jakarta.annotation.Nullable Boolean _private) throws RestClientResponseException {
        return createDatabaseRequestCreation(createDatabaseRequest, _private);
    }

    /**
     * Create entries for database
     * &gt; **Early access:** Entry writes are available only on enrolled Confluence &gt; sites. Other sites return &#x60;403 FEATURE_NOT_ENABLED&#x60;. OAuth scopes alone &gt; don&#39;t enable access.  Creates entries (rows) in an existing database, appending them in input order. Entry values are keyed by field ID; use Get fields for database (&#x60;GET /databases/{id}/fields&#x60;) to map field IDs to names and select options. Text, number, checkbox, date, and select fields are writable.  Omitted fields use their configured defaults, where applicable. Explicit clears suppress defaults. Each entry must supply at least one field value. The batch is validated and saved as a single operation; validation failures do not persist partial results. Success returns entry IDs and zero-based request indexes.  These operations don&#39;t deduplicate requests or replay saved responses. Retrying can create duplicate entries. After &#x60;WRITE_OUTCOME_UNKNOWN&#x60;, a gateway failure, or a lost response, the write may have saved. Reconcile before deciding to retry.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff. An immediate read cannot prove that a write failed.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view and edit the database and view its corresponding space.
     * <p><b>200</b> - Returned if the database entries are successfully created.
     * <p><b>400</b> - Returned with &#x60;INVALID_REQUEST&#x60; for a malformed request body or an invalid entry or field UUID, &#x60;INVALID_ENTRY_COUNT&#x60; for an empty batch or more than 100 entries, &#x60;INVALID_FIELD_VALUE&#x60; for an invalid value or a field-type mismatch, &#x60;UNKNOWN_FIELD&#x60; for an unknown field UUID, &#x60;FIELD_NOT_WRITABLE&#x60; for an unsupported field type, or &#x60;DUPLICATE_ENTRY_ID&#x60; for repeated PATCH entry IDs. Unknown object properties and read-only value metadata are rejected. &#x60;If-Match&#x60; and &#x60;If-None-Match&#x60; return &#x60;UNSUPPORTED_PRECONDITION&#x60;.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned with &#x60;FEATURE_NOT_ENABLED&#x60; when an authenticated request to &#x60;POST /databases/{id}/entries&#x60; or &#x60;PATCH /databases/{id}/entries&#x60; is made from a site where the Database Write API is not enabled. The response is the same regardless of whether the database exists.  Early access—participating sites only. OAuth scopes alone do not enable access to these Write operations.  App access or authorization policies can also return 403; those platform responses do not guarantee a Databases error envelope.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database is unavailable or the caller lacks view or edit permission. These cases are intentionally indistinguishable. PATCH returns &#x60;ENTRY_NOT_FOUND&#x60; when a target entry does not exist in an accessible database.
     * <p><b>413</b> - Returned with &#x60;REQUEST_TOO_LARGE&#x60; when the request body exceeds 5 MiB (5,242,880 bytes), another write-processing size budget is exceeded, or the prepared response is too large. Reducing the request body or batch size may help.  &#x60;DATABASE_TOO_LARGE&#x60; means the existing database exceeds the stored-snapshot size limit. Splitting the batch does not bypass this limit. Neither error saves changes from the request.
     * <p><b>415</b> - Returned when the request Content-Type is not application/json.
     * <p><b>429</b> - Returned with &#x60;ADMISSION_LIMIT_EXCEEDED&#x60; when too many concurrent entry write requests are in progress. The request is rejected before any changes are saved. Honor &#x60;Retry-After&#x60; when supplied and retry with backoff.  Other services handling the request can also throttle it. Those responses do not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>500</b> - Returned with &#x60;WRITE_FAILED&#x60; when execution fails before saving, or &#x60;RESPONSE_VALIDATION_FAILED&#x60; when the server-generated response fails schema validation before persistence. Neither error saves changes from the request.  &#x60;WRITE_OUTCOME_UNKNOWN&#x60; indicates that persistence cannot be confirmed or a reliable success response cannot be returned. An unknown outcome does not mean the write failed. Retrying POST can create duplicate entries; retrying PATCH can overwrite intervening edits. Reconcile before deciding to retry. Reads may be stale and do not provide immediate proof of failure.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.  If a request times out and you cannot confirm the outcome, check the database before retrying. Retrying POST can create duplicate rows, and retrying PATCH can overwrite newer edits. Reads may be stale, so an immediate GET does not prove that the write failed.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param databaseCreateEntriesRequest The databaseCreateEntriesRequest parameter
     * @return DatabaseEntryWriteResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec createDatabaseEntriesRequestCreation(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nonnull DatabaseCreateEntriesRequest databaseCreateEntriesRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling createDatabaseEntries", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'databaseCreateEntriesRequest' is set
        if (databaseCreateEntriesRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'databaseCreateEntriesRequest' when calling createDatabaseEntries", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<DatabaseEntryWriteResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/entries", HttpMethod.POST, pathParams, localVarQueryParams, databaseCreateEntriesRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Create entries for database
     * &gt; **Early access:** Entry writes are available only on enrolled Confluence &gt; sites. Other sites return &#x60;403 FEATURE_NOT_ENABLED&#x60;. OAuth scopes alone &gt; don&#39;t enable access.  Creates entries (rows) in an existing database, appending them in input order. Entry values are keyed by field ID; use Get fields for database (&#x60;GET /databases/{id}/fields&#x60;) to map field IDs to names and select options. Text, number, checkbox, date, and select fields are writable.  Omitted fields use their configured defaults, where applicable. Explicit clears suppress defaults. Each entry must supply at least one field value. The batch is validated and saved as a single operation; validation failures do not persist partial results. Success returns entry IDs and zero-based request indexes.  These operations don&#39;t deduplicate requests or replay saved responses. Retrying can create duplicate entries. After &#x60;WRITE_OUTCOME_UNKNOWN&#x60;, a gateway failure, or a lost response, the write may have saved. Reconcile before deciding to retry.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff. An immediate read cannot prove that a write failed.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view and edit the database and view its corresponding space.
     * <p><b>200</b> - Returned if the database entries are successfully created.
     * <p><b>400</b> - Returned with &#x60;INVALID_REQUEST&#x60; for a malformed request body or an invalid entry or field UUID, &#x60;INVALID_ENTRY_COUNT&#x60; for an empty batch or more than 100 entries, &#x60;INVALID_FIELD_VALUE&#x60; for an invalid value or a field-type mismatch, &#x60;UNKNOWN_FIELD&#x60; for an unknown field UUID, &#x60;FIELD_NOT_WRITABLE&#x60; for an unsupported field type, or &#x60;DUPLICATE_ENTRY_ID&#x60; for repeated PATCH entry IDs. Unknown object properties and read-only value metadata are rejected. &#x60;If-Match&#x60; and &#x60;If-None-Match&#x60; return &#x60;UNSUPPORTED_PRECONDITION&#x60;.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned with &#x60;FEATURE_NOT_ENABLED&#x60; when an authenticated request to &#x60;POST /databases/{id}/entries&#x60; or &#x60;PATCH /databases/{id}/entries&#x60; is made from a site where the Database Write API is not enabled. The response is the same regardless of whether the database exists.  Early access—participating sites only. OAuth scopes alone do not enable access to these Write operations.  App access or authorization policies can also return 403; those platform responses do not guarantee a Databases error envelope.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database is unavailable or the caller lacks view or edit permission. These cases are intentionally indistinguishable. PATCH returns &#x60;ENTRY_NOT_FOUND&#x60; when a target entry does not exist in an accessible database.
     * <p><b>413</b> - Returned with &#x60;REQUEST_TOO_LARGE&#x60; when the request body exceeds 5 MiB (5,242,880 bytes), another write-processing size budget is exceeded, or the prepared response is too large. Reducing the request body or batch size may help.  &#x60;DATABASE_TOO_LARGE&#x60; means the existing database exceeds the stored-snapshot size limit. Splitting the batch does not bypass this limit. Neither error saves changes from the request.
     * <p><b>415</b> - Returned when the request Content-Type is not application/json.
     * <p><b>429</b> - Returned with &#x60;ADMISSION_LIMIT_EXCEEDED&#x60; when too many concurrent entry write requests are in progress. The request is rejected before any changes are saved. Honor &#x60;Retry-After&#x60; when supplied and retry with backoff.  Other services handling the request can also throttle it. Those responses do not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>500</b> - Returned with &#x60;WRITE_FAILED&#x60; when execution fails before saving, or &#x60;RESPONSE_VALIDATION_FAILED&#x60; when the server-generated response fails schema validation before persistence. Neither error saves changes from the request.  &#x60;WRITE_OUTCOME_UNKNOWN&#x60; indicates that persistence cannot be confirmed or a reliable success response cannot be returned. An unknown outcome does not mean the write failed. Retrying POST can create duplicate entries; retrying PATCH can overwrite intervening edits. Reconcile before deciding to retry. Reads may be stale and do not provide immediate proof of failure.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.  If a request times out and you cannot confirm the outcome, check the database before retrying. Retrying POST can create duplicate rows, and retrying PATCH can overwrite newer edits. Reads may be stale, so an immediate GET does not prove that the write failed.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param databaseCreateEntriesRequest The databaseCreateEntriesRequest parameter
     * @return DatabaseEntryWriteResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public DatabaseEntryWriteResponse createDatabaseEntries(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nonnull DatabaseCreateEntriesRequest databaseCreateEntriesRequest) throws RestClientResponseException {
        ParameterizedTypeReference<DatabaseEntryWriteResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createDatabaseEntriesRequestCreation(id, databaseCreateEntriesRequest).body(localVarReturnType);
    }

    /**
     * Create entries for database
     * &gt; **Early access:** Entry writes are available only on enrolled Confluence &gt; sites. Other sites return &#x60;403 FEATURE_NOT_ENABLED&#x60;. OAuth scopes alone &gt; don&#39;t enable access.  Creates entries (rows) in an existing database, appending them in input order. Entry values are keyed by field ID; use Get fields for database (&#x60;GET /databases/{id}/fields&#x60;) to map field IDs to names and select options. Text, number, checkbox, date, and select fields are writable.  Omitted fields use their configured defaults, where applicable. Explicit clears suppress defaults. Each entry must supply at least one field value. The batch is validated and saved as a single operation; validation failures do not persist partial results. Success returns entry IDs and zero-based request indexes.  These operations don&#39;t deduplicate requests or replay saved responses. Retrying can create duplicate entries. After &#x60;WRITE_OUTCOME_UNKNOWN&#x60;, a gateway failure, or a lost response, the write may have saved. Reconcile before deciding to retry.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff. An immediate read cannot prove that a write failed.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view and edit the database and view its corresponding space.
     * <p><b>200</b> - Returned if the database entries are successfully created.
     * <p><b>400</b> - Returned with &#x60;INVALID_REQUEST&#x60; for a malformed request body or an invalid entry or field UUID, &#x60;INVALID_ENTRY_COUNT&#x60; for an empty batch or more than 100 entries, &#x60;INVALID_FIELD_VALUE&#x60; for an invalid value or a field-type mismatch, &#x60;UNKNOWN_FIELD&#x60; for an unknown field UUID, &#x60;FIELD_NOT_WRITABLE&#x60; for an unsupported field type, or &#x60;DUPLICATE_ENTRY_ID&#x60; for repeated PATCH entry IDs. Unknown object properties and read-only value metadata are rejected. &#x60;If-Match&#x60; and &#x60;If-None-Match&#x60; return &#x60;UNSUPPORTED_PRECONDITION&#x60;.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned with &#x60;FEATURE_NOT_ENABLED&#x60; when an authenticated request to &#x60;POST /databases/{id}/entries&#x60; or &#x60;PATCH /databases/{id}/entries&#x60; is made from a site where the Database Write API is not enabled. The response is the same regardless of whether the database exists.  Early access—participating sites only. OAuth scopes alone do not enable access to these Write operations.  App access or authorization policies can also return 403; those platform responses do not guarantee a Databases error envelope.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database is unavailable or the caller lacks view or edit permission. These cases are intentionally indistinguishable. PATCH returns &#x60;ENTRY_NOT_FOUND&#x60; when a target entry does not exist in an accessible database.
     * <p><b>413</b> - Returned with &#x60;REQUEST_TOO_LARGE&#x60; when the request body exceeds 5 MiB (5,242,880 bytes), another write-processing size budget is exceeded, or the prepared response is too large. Reducing the request body or batch size may help.  &#x60;DATABASE_TOO_LARGE&#x60; means the existing database exceeds the stored-snapshot size limit. Splitting the batch does not bypass this limit. Neither error saves changes from the request.
     * <p><b>415</b> - Returned when the request Content-Type is not application/json.
     * <p><b>429</b> - Returned with &#x60;ADMISSION_LIMIT_EXCEEDED&#x60; when too many concurrent entry write requests are in progress. The request is rejected before any changes are saved. Honor &#x60;Retry-After&#x60; when supplied and retry with backoff.  Other services handling the request can also throttle it. Those responses do not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>500</b> - Returned with &#x60;WRITE_FAILED&#x60; when execution fails before saving, or &#x60;RESPONSE_VALIDATION_FAILED&#x60; when the server-generated response fails schema validation before persistence. Neither error saves changes from the request.  &#x60;WRITE_OUTCOME_UNKNOWN&#x60; indicates that persistence cannot be confirmed or a reliable success response cannot be returned. An unknown outcome does not mean the write failed. Retrying POST can create duplicate entries; retrying PATCH can overwrite intervening edits. Reconcile before deciding to retry. Reads may be stale and do not provide immediate proof of failure.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.  If a request times out and you cannot confirm the outcome, check the database before retrying. Retrying POST can create duplicate rows, and retrying PATCH can overwrite newer edits. Reads may be stale, so an immediate GET does not prove that the write failed.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param databaseCreateEntriesRequest The databaseCreateEntriesRequest parameter
     * @return ResponseEntity&lt;DatabaseEntryWriteResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<DatabaseEntryWriteResponse> createDatabaseEntriesWithHttpInfo(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nonnull DatabaseCreateEntriesRequest databaseCreateEntriesRequest) throws RestClientResponseException {
        ParameterizedTypeReference<DatabaseEntryWriteResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return createDatabaseEntriesRequestCreation(id, databaseCreateEntriesRequest).toEntity(localVarReturnType);
    }

    /**
     * Create entries for database
     * &gt; **Early access:** Entry writes are available only on enrolled Confluence &gt; sites. Other sites return &#x60;403 FEATURE_NOT_ENABLED&#x60;. OAuth scopes alone &gt; don&#39;t enable access.  Creates entries (rows) in an existing database, appending them in input order. Entry values are keyed by field ID; use Get fields for database (&#x60;GET /databases/{id}/fields&#x60;) to map field IDs to names and select options. Text, number, checkbox, date, and select fields are writable.  Omitted fields use their configured defaults, where applicable. Explicit clears suppress defaults. Each entry must supply at least one field value. The batch is validated and saved as a single operation; validation failures do not persist partial results. Success returns entry IDs and zero-based request indexes.  These operations don&#39;t deduplicate requests or replay saved responses. Retrying can create duplicate entries. After &#x60;WRITE_OUTCOME_UNKNOWN&#x60;, a gateway failure, or a lost response, the write may have saved. Reconcile before deciding to retry.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff. An immediate read cannot prove that a write failed.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view and edit the database and view its corresponding space.
     * <p><b>200</b> - Returned if the database entries are successfully created.
     * <p><b>400</b> - Returned with &#x60;INVALID_REQUEST&#x60; for a malformed request body or an invalid entry or field UUID, &#x60;INVALID_ENTRY_COUNT&#x60; for an empty batch or more than 100 entries, &#x60;INVALID_FIELD_VALUE&#x60; for an invalid value or a field-type mismatch, &#x60;UNKNOWN_FIELD&#x60; for an unknown field UUID, &#x60;FIELD_NOT_WRITABLE&#x60; for an unsupported field type, or &#x60;DUPLICATE_ENTRY_ID&#x60; for repeated PATCH entry IDs. Unknown object properties and read-only value metadata are rejected. &#x60;If-Match&#x60; and &#x60;If-None-Match&#x60; return &#x60;UNSUPPORTED_PRECONDITION&#x60;.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned with &#x60;FEATURE_NOT_ENABLED&#x60; when an authenticated request to &#x60;POST /databases/{id}/entries&#x60; or &#x60;PATCH /databases/{id}/entries&#x60; is made from a site where the Database Write API is not enabled. The response is the same regardless of whether the database exists.  Early access—participating sites only. OAuth scopes alone do not enable access to these Write operations.  App access or authorization policies can also return 403; those platform responses do not guarantee a Databases error envelope.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database is unavailable or the caller lacks view or edit permission. These cases are intentionally indistinguishable. PATCH returns &#x60;ENTRY_NOT_FOUND&#x60; when a target entry does not exist in an accessible database.
     * <p><b>413</b> - Returned with &#x60;REQUEST_TOO_LARGE&#x60; when the request body exceeds 5 MiB (5,242,880 bytes), another write-processing size budget is exceeded, or the prepared response is too large. Reducing the request body or batch size may help.  &#x60;DATABASE_TOO_LARGE&#x60; means the existing database exceeds the stored-snapshot size limit. Splitting the batch does not bypass this limit. Neither error saves changes from the request.
     * <p><b>415</b> - Returned when the request Content-Type is not application/json.
     * <p><b>429</b> - Returned with &#x60;ADMISSION_LIMIT_EXCEEDED&#x60; when too many concurrent entry write requests are in progress. The request is rejected before any changes are saved. Honor &#x60;Retry-After&#x60; when supplied and retry with backoff.  Other services handling the request can also throttle it. Those responses do not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>500</b> - Returned with &#x60;WRITE_FAILED&#x60; when execution fails before saving, or &#x60;RESPONSE_VALIDATION_FAILED&#x60; when the server-generated response fails schema validation before persistence. Neither error saves changes from the request.  &#x60;WRITE_OUTCOME_UNKNOWN&#x60; indicates that persistence cannot be confirmed or a reliable success response cannot be returned. An unknown outcome does not mean the write failed. Retrying POST can create duplicate entries; retrying PATCH can overwrite intervening edits. Reconcile before deciding to retry. Reads may be stale and do not provide immediate proof of failure.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.  If a request times out and you cannot confirm the outcome, check the database before retrying. Retrying POST can create duplicate rows, and retrying PATCH can overwrite newer edits. Reads may be stale, so an immediate GET does not prove that the write failed.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param databaseCreateEntriesRequest The databaseCreateEntriesRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec createDatabaseEntriesWithResponseSpec(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nonnull DatabaseCreateEntriesRequest databaseCreateEntriesRequest) throws RestClientResponseException {
        return createDatabaseEntriesRequestCreation(id, databaseCreateEntriesRequest);
    }

    /**
     * Delete database
     * Delete a database by id.  Deleting a database moves the database to the trash, where it can be restored later  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space. Permission to delete databases in the space.
     * <p><b>204</b> - Returned if the database was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided database does not exist - The user does not have permissions to view the database - The user does not have the needed permissions to delete a database in the space
     * @param id The ID of the database to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec deleteDatabaseRequestCreation(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling deleteDatabase", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        return apiClient.invokeAPI("/databases/{id}", HttpMethod.DELETE, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Delete database
     * Delete a database by id.  Deleting a database moves the database to the trash, where it can be restored later  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space. Permission to delete databases in the space.
     * <p><b>204</b> - Returned if the database was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided database does not exist - The user does not have permissions to view the database - The user does not have the needed permissions to delete a database in the space
     * @param id The ID of the database to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public void deleteDatabase(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        deleteDatabaseRequestCreation(id).body(localVarReturnType);
    }

    /**
     * Delete database
     * Delete a database by id.  Deleting a database moves the database to the trash, where it can be restored later  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space. Permission to delete databases in the space.
     * <p><b>204</b> - Returned if the database was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided database does not exist - The user does not have permissions to view the database - The user does not have the needed permissions to delete a database in the space
     * @param id The ID of the database to be deleted.
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Void> deleteDatabaseWithHttpInfo(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        ParameterizedTypeReference<Void> localVarReturnType = new ParameterizedTypeReference<>() {};
        return deleteDatabaseRequestCreation(id).toEntity(localVarReturnType);
    }

    /**
     * Delete database
     * Delete a database by id.  Deleting a database moves the database to the trash, where it can be restored later  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space. Permission to delete databases in the space.
     * <p><b>204</b> - Returned if the database was successfully deleted.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided database does not exist - The user does not have permissions to view the database - The user does not have the needed permissions to delete a database in the space
     * @param id The ID of the database to be deleted.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec deleteDatabaseWithResponseSpec(@jakarta.annotation.Nonnull Long id) throws RestClientResponseException {
        return deleteDatabaseRequestCreation(id);
    }

    /**
     * Get database by id
     * Returns a specific database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested database or the database was not found.
     * @param id The ID of the database to be returned
     * @param includeCollaborators Includes collaborators on the database.
     * @param includeDirectChildren Includes direct children of the database, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @param includeOperations Includes operations associated with this database in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this database in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return CreateDatabase200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getDatabaseByIdRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getDatabaseById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-collaborators", includeCollaborators));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-direct-children", includeDirectChildren));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-operations", includeOperations));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-properties", includeProperties));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<CreateDatabase200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get database by id
     * Returns a specific database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested database or the database was not found.
     * @param id The ID of the database to be returned
     * @param includeCollaborators Includes collaborators on the database.
     * @param includeDirectChildren Includes direct children of the database, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @param includeOperations Includes operations associated with this database in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this database in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return CreateDatabase200Response
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public CreateDatabase200Response getDatabaseById(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties) throws RestClientResponseException {
        ParameterizedTypeReference<CreateDatabase200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseByIdRequestCreation(id, includeCollaborators, includeDirectChildren, includeOperations, includeProperties).body(localVarReturnType);
    }

    /**
     * Get database by id
     * Returns a specific database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested database or the database was not found.
     * @param id The ID of the database to be returned
     * @param includeCollaborators Includes collaborators on the database.
     * @param includeDirectChildren Includes direct children of the database, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @param includeOperations Includes operations associated with this database in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this database in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return ResponseEntity&lt;CreateDatabase200Response&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<CreateDatabase200Response> getDatabaseByIdWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties) throws RestClientResponseException {
        ParameterizedTypeReference<CreateDatabase200Response> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseByIdRequestCreation(id, includeCollaborators, includeDirectChildren, includeOperations, includeProperties).toEntity(localVarReturnType);
    }

    /**
     * Get database by id
     * Returns a specific database.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested database or the database was not found.
     * @param id The ID of the database to be returned
     * @param includeCollaborators Includes collaborators on the database.
     * @param includeDirectChildren Includes direct children of the database, as defined in the &#x60;ChildrenResponse&#x60; object.
     * @param includeOperations Includes operations associated with this database in the response, as defined in the &#x60;Operation&#x60; object. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @param includeProperties Includes content properties associated with this database in the response. The number of results will be limited to 50 and sorted in the default sort order. A &#x60;meta&#x60; and &#x60;_links&#x60; property will be present to indicate if more results are available and a link to retrieve the rest of the results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getDatabaseByIdWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable Boolean includeCollaborators, @jakarta.annotation.Nullable Boolean includeDirectChildren, @jakarta.annotation.Nullable Boolean includeOperations, @jakarta.annotation.Nullable Boolean includeProperties) throws RestClientResponseException {
        return getDatabaseByIdRequestCreation(id, includeCollaborators, includeDirectChildren, includeOperations, includeProperties);
    }

    /**
     * Get entries for database
     * Returns the entries (rows) of a database, with optional filtering, sorting, and cursor-based pagination. Entry values are keyed by field ID; use Get fields for database (&#x60;GET /databases/{id}/fields&#x60;) to map field IDs to names.  Filtering is expressed with bracket-scoped query parameters keyed on field ID. The exact operators vary by field type and are documented on the &#x60;filter&#x60; parameter. Multiple filters are combined with AND. Unsupported operators and non-filterable fields return distinct structured &#x60;400&#x60; responses.  Pagination uses opaque, offset-based continuation tokens and is best effort while a database is changing. Concurrent inserts, deletes, or changes to a sort value can cause duplicate or omitted rows across pages. Restart from the first page when a consistent export is required.  Results are based on the database, not a particular view. A view&#39;s filters, sorting, grouping, and field visibility do not affect the response.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database entries are returned.
     * <p><b>304</b> - Returned without a body when &#x60;If-None-Match&#x60; matches the selected representation. A &#x60;304 Not Modified&#x60; means that the selected representation has not changed. It does not guarantee that a recent upstream write has finished propagating. A &#x60;304&#x60; for one endpoint, query, or page says nothing about any other representation.
     * <p><b>400</b> - Returned for invalid pagination, filtering, or sorting input. &#x60;INVALID_CURSOR&#x60; is limited to malformed or structurally invalid tokens; &#x60;UNSUPPORTED_CURSOR_VERSION&#x60; identifies a decoded unsupported version; and &#x60;CURSOR_QUERY_MISMATCH&#x60; identifies a well-formed cursor used with a different database, collection endpoint, filter, sort, or page size. &#x60;UNSUPPORTED_FILTER_OPERATOR&#x60; identifies either an unknown operator or one that the referenced field type does not support. Other possible codes are &#x60;INVALID_PAGE_LIMIT&#x60;, &#x60;INVALID_FILTER&#x60;, &#x60;FIELD_NOT_FILTERABLE&#x60;, &#x60;INVALID_SORT&#x60;, &#x60;UNSUPPORTED_SORT_MODIFIER&#x60;, and &#x60;FIELD_NOT_SORTABLE&#x60;.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned when an authenticated request is forbidden by an applicable app access or authorization policy. Only the HTTP status is part of the Databases contract.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database does not exist, cannot be returned, the feature is unavailable, or the caller lacks permission to view it. These cases are intentionally indistinguishable.
     * <p><b>413</b> - Returned with &#x60;DATABASE_TOO_LARGE&#x60; when the database exceeds a database-wide size limit evaluated before pagination or a serialized-response size limit. The error detail identifies the limit exceeded. Pagination, filtering, and a smaller limit do not bypass the database-wide limit.
     * <p><b>429</b> - Returned when the request is throttled by a service handling the request. This response does not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param limit Maximum number of results to return. The value must be a positive integer without a sign, decimal point, or leading zero. The default is 50 and the maximum is 250.
     * @param cursor Opaque, offset-based continuation token obtained from &#x60;_links.next&#x60; or the &#x60;Link&#x60; response header. A cursor is scoped to the database, collection endpoint, filters, sort, and page size that produced it. Reusing a well-formed cursor with any different query context returns &#x60;CURSOR_QUERY_MISMATCH&#x60;; malformed or structurally invalid cursors return &#x60;INVALID_CURSOR&#x60;, and a decoded but unsupported version returns &#x60;UNSUPPORTED_CURSOR_VERSION&#x60;.  Cursor versions remain decodable for at least 24 hours, but the API does not promise TTL-expiration detection. Cursors are continuation state, not caller-scoped credentials, and authorization is re-evaluated on every request. Their query-context fingerprint is unsigned and must not be treated as authentication or tamper protection.  Pagination is best effort under concurrent mutation. Inserts, deletes, or changes to sort values can cause duplicate or omitted rows; restart from the first page when a consistent export is required.
     * @param ifNoneMatch One or more entity tags previously returned for this exact request URL. A matching strong or weak validator returns &#x60;304&#x60; with no response body.
     * @param sort Used to sort the result by a single field ID. Prefix the field ID with &#x60;-&#x60; to sort in descending order. Text, number, checkbox, date, select, and hyperlink fields are sortable. Other field types return &#x60;FIELD_NOT_SORTABLE&#x60;. The &#x60;fieldId:modifier&#x60; form is reserved and returns &#x60;UNSUPPORTED_SORT_MODIFIER&#x60;.  Empty values sort after non-empty values in both directions. Text uses the projected &#x60;plain&#x60; value and fixed, locale-independent &#x60;en-US&#x60; collation with numeric comparison and upper-case before lower-case. Numbers compare numerically, checkboxes order &#x60;false&#x60; before &#x60;true&#x60;, and select values use configured option order. Date-only values compare chronologically; datetime values compare as absolute UTC instants. For hyperlinks, each link&#39;s key is its non-empty label or, when the label is absent or empty, its URL. A multi-link value uses the minimum link key under the same fixed string collation. AI Summary and all dependency-backed field types are not sortable.
     * @param filter Filters entries by field value. Bracket-scoped on field ID, for example &#x60;filter[fieldId]&#x3D;value&#x60;. The grammar forms are: - &#x60;filter[fieldId]&#x3D;value&#x60; (implicit equality) - &#x60;filter[fieldId]&#x3D;eq:value&#x60; (explicit equality) - &#x60;filter[fieldId]&#x3D;in:value1,value2&#x60; - &#x60;filter[fieldId]&#x3D;$empty&#x60; - &#x60;filter[fieldId][gte|lte|gt|lt]&#x3D;value&#x60; (date and number fields only)  The supported capability matrix is:  | Field type | Operators | | --- | --- | | &#x60;text&#x60; | &#x60;eq&#x60;, &#x60;$empty&#x60; | | &#x60;number&#x60; | &#x60;eq&#x60;, &#x60;in&#x60;, &#x60;gte&#x60;, &#x60;lte&#x60;, &#x60;gt&#x60;, &#x60;lt&#x60;, &#x60;$empty&#x60; | | &#x60;checkbox&#x60; | &#x60;eq&#x60; | | &#x60;date&#x60; | &#x60;eq&#x60;, &#x60;gte&#x60;, &#x60;lte&#x60;, &#x60;gt&#x60;, &#x60;lt&#x60;, &#x60;$empty&#x60; | | &#x60;select&#x60; | &#x60;eq&#x60;, &#x60;in&#x60;, &#x60;$empty&#x60; | | &#x60;user&#x60;, &#x60;pageLink&#x60;, &#x60;jiraIssue&#x60;, &#x60;entryLink&#x60; | &#x60;eq&#x60;, &#x60;in&#x60;, &#x60;$empty&#x60; | | &#x60;attachment&#x60; | &#x60;$empty&#x60; only | | all other field types | not filterable |  Bare equality and &#x60;eq:&#x60; use projected scalar identifiers; &#x60;in:&#x60; uses a comma-separated list of those identifiers. Text and reference-field values remain strings even when they resemble booleans, &#x60;null&#x60;, numbers, operators, or sentinels. Checkbox accepts only boolean equality, and an unset checkbox is treated as &#x60;false&#x60;. Date values must match the field&#39;s &#x60;includesTime&#x60; mode: &#x60;YYYY-MM-DD&#x60; for a date-only field, or an offset-bearing datetime for a datetime field. Number values are canonical finite decimals.  An initial &#x60;&lt;prefix&gt;:&#x60; is operator-like only when the colon is not immediately followed by &#x60;/&#x60;, so a URL such as &#x60;https://example.com&#x60; is an ordinary bare literal. A recognized leading &#x60;eq:&#x60; or &#x60;in:&#x60; selects that operator; any unknown operator-like prefix is an unsupported operator. Use explicit equality to escape a literal containing such a prefix, for example &#x60;eq:foo:bar&#x60;. A leading &#x60;$&#x60; is reserved for sentinels: &#x60;$empty&#x60; is accepted only where the matrix lists it, while &#x60;eq:$value&#x60; compares the literal string &#x60;$value&#x60;. An unknown bare &#x60;$...&#x60; value returns &#x60;INVALID_FILTER&#x60;. The &#x60;in:&#x60; syntax treats every comma as a value delimiter and provides no escaping for commas within a member. Use equality for a single comma-bearing literal; such a literal cannot be included as one member of a multi-value &#x60;in:&#x60; expression. An unknown operator, or an operator unsupported by the referenced field type, returns &#x60;UNSUPPORTED_FILTER_OPERATOR&#x60;. A field type with no filtering support returns &#x60;FIELD_NOT_FILTERABLE&#x60;.  Note: This two-level nesting pattern is not represented portably across OpenAPI generators. Consumers may need to construct the bracket-scoped parameter names explicitly.
     * @return DatabaseEntryListResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getDatabaseEntriesRequestCreation(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable String ifNoneMatch, @jakarta.annotation.Nullable String sort, @jakarta.annotation.Nullable Map<String, Object> filter) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getDatabaseEntries", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "sort", sort));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "filter", filter));

        if (ifNoneMatch != null) {
            headerParams.add("If-None-Match", apiClient.parameterToString(ifNoneMatch));
        }

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<DatabaseEntryListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/entries", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get entries for database
     * Returns the entries (rows) of a database, with optional filtering, sorting, and cursor-based pagination. Entry values are keyed by field ID; use Get fields for database (&#x60;GET /databases/{id}/fields&#x60;) to map field IDs to names.  Filtering is expressed with bracket-scoped query parameters keyed on field ID. The exact operators vary by field type and are documented on the &#x60;filter&#x60; parameter. Multiple filters are combined with AND. Unsupported operators and non-filterable fields return distinct structured &#x60;400&#x60; responses.  Pagination uses opaque, offset-based continuation tokens and is best effort while a database is changing. Concurrent inserts, deletes, or changes to a sort value can cause duplicate or omitted rows across pages. Restart from the first page when a consistent export is required.  Results are based on the database, not a particular view. A view&#39;s filters, sorting, grouping, and field visibility do not affect the response.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database entries are returned.
     * <p><b>304</b> - Returned without a body when &#x60;If-None-Match&#x60; matches the selected representation. A &#x60;304 Not Modified&#x60; means that the selected representation has not changed. It does not guarantee that a recent upstream write has finished propagating. A &#x60;304&#x60; for one endpoint, query, or page says nothing about any other representation.
     * <p><b>400</b> - Returned for invalid pagination, filtering, or sorting input. &#x60;INVALID_CURSOR&#x60; is limited to malformed or structurally invalid tokens; &#x60;UNSUPPORTED_CURSOR_VERSION&#x60; identifies a decoded unsupported version; and &#x60;CURSOR_QUERY_MISMATCH&#x60; identifies a well-formed cursor used with a different database, collection endpoint, filter, sort, or page size. &#x60;UNSUPPORTED_FILTER_OPERATOR&#x60; identifies either an unknown operator or one that the referenced field type does not support. Other possible codes are &#x60;INVALID_PAGE_LIMIT&#x60;, &#x60;INVALID_FILTER&#x60;, &#x60;FIELD_NOT_FILTERABLE&#x60;, &#x60;INVALID_SORT&#x60;, &#x60;UNSUPPORTED_SORT_MODIFIER&#x60;, and &#x60;FIELD_NOT_SORTABLE&#x60;.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned when an authenticated request is forbidden by an applicable app access or authorization policy. Only the HTTP status is part of the Databases contract.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database does not exist, cannot be returned, the feature is unavailable, or the caller lacks permission to view it. These cases are intentionally indistinguishable.
     * <p><b>413</b> - Returned with &#x60;DATABASE_TOO_LARGE&#x60; when the database exceeds a database-wide size limit evaluated before pagination or a serialized-response size limit. The error detail identifies the limit exceeded. Pagination, filtering, and a smaller limit do not bypass the database-wide limit.
     * <p><b>429</b> - Returned when the request is throttled by a service handling the request. This response does not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param limit Maximum number of results to return. The value must be a positive integer without a sign, decimal point, or leading zero. The default is 50 and the maximum is 250.
     * @param cursor Opaque, offset-based continuation token obtained from &#x60;_links.next&#x60; or the &#x60;Link&#x60; response header. A cursor is scoped to the database, collection endpoint, filters, sort, and page size that produced it. Reusing a well-formed cursor with any different query context returns &#x60;CURSOR_QUERY_MISMATCH&#x60;; malformed or structurally invalid cursors return &#x60;INVALID_CURSOR&#x60;, and a decoded but unsupported version returns &#x60;UNSUPPORTED_CURSOR_VERSION&#x60;.  Cursor versions remain decodable for at least 24 hours, but the API does not promise TTL-expiration detection. Cursors are continuation state, not caller-scoped credentials, and authorization is re-evaluated on every request. Their query-context fingerprint is unsigned and must not be treated as authentication or tamper protection.  Pagination is best effort under concurrent mutation. Inserts, deletes, or changes to sort values can cause duplicate or omitted rows; restart from the first page when a consistent export is required.
     * @param ifNoneMatch One or more entity tags previously returned for this exact request URL. A matching strong or weak validator returns &#x60;304&#x60; with no response body.
     * @param sort Used to sort the result by a single field ID. Prefix the field ID with &#x60;-&#x60; to sort in descending order. Text, number, checkbox, date, select, and hyperlink fields are sortable. Other field types return &#x60;FIELD_NOT_SORTABLE&#x60;. The &#x60;fieldId:modifier&#x60; form is reserved and returns &#x60;UNSUPPORTED_SORT_MODIFIER&#x60;.  Empty values sort after non-empty values in both directions. Text uses the projected &#x60;plain&#x60; value and fixed, locale-independent &#x60;en-US&#x60; collation with numeric comparison and upper-case before lower-case. Numbers compare numerically, checkboxes order &#x60;false&#x60; before &#x60;true&#x60;, and select values use configured option order. Date-only values compare chronologically; datetime values compare as absolute UTC instants. For hyperlinks, each link&#39;s key is its non-empty label or, when the label is absent or empty, its URL. A multi-link value uses the minimum link key under the same fixed string collation. AI Summary and all dependency-backed field types are not sortable.
     * @param filter Filters entries by field value. Bracket-scoped on field ID, for example &#x60;filter[fieldId]&#x3D;value&#x60;. The grammar forms are: - &#x60;filter[fieldId]&#x3D;value&#x60; (implicit equality) - &#x60;filter[fieldId]&#x3D;eq:value&#x60; (explicit equality) - &#x60;filter[fieldId]&#x3D;in:value1,value2&#x60; - &#x60;filter[fieldId]&#x3D;$empty&#x60; - &#x60;filter[fieldId][gte|lte|gt|lt]&#x3D;value&#x60; (date and number fields only)  The supported capability matrix is:  | Field type | Operators | | --- | --- | | &#x60;text&#x60; | &#x60;eq&#x60;, &#x60;$empty&#x60; | | &#x60;number&#x60; | &#x60;eq&#x60;, &#x60;in&#x60;, &#x60;gte&#x60;, &#x60;lte&#x60;, &#x60;gt&#x60;, &#x60;lt&#x60;, &#x60;$empty&#x60; | | &#x60;checkbox&#x60; | &#x60;eq&#x60; | | &#x60;date&#x60; | &#x60;eq&#x60;, &#x60;gte&#x60;, &#x60;lte&#x60;, &#x60;gt&#x60;, &#x60;lt&#x60;, &#x60;$empty&#x60; | | &#x60;select&#x60; | &#x60;eq&#x60;, &#x60;in&#x60;, &#x60;$empty&#x60; | | &#x60;user&#x60;, &#x60;pageLink&#x60;, &#x60;jiraIssue&#x60;, &#x60;entryLink&#x60; | &#x60;eq&#x60;, &#x60;in&#x60;, &#x60;$empty&#x60; | | &#x60;attachment&#x60; | &#x60;$empty&#x60; only | | all other field types | not filterable |  Bare equality and &#x60;eq:&#x60; use projected scalar identifiers; &#x60;in:&#x60; uses a comma-separated list of those identifiers. Text and reference-field values remain strings even when they resemble booleans, &#x60;null&#x60;, numbers, operators, or sentinels. Checkbox accepts only boolean equality, and an unset checkbox is treated as &#x60;false&#x60;. Date values must match the field&#39;s &#x60;includesTime&#x60; mode: &#x60;YYYY-MM-DD&#x60; for a date-only field, or an offset-bearing datetime for a datetime field. Number values are canonical finite decimals.  An initial &#x60;&lt;prefix&gt;:&#x60; is operator-like only when the colon is not immediately followed by &#x60;/&#x60;, so a URL such as &#x60;https://example.com&#x60; is an ordinary bare literal. A recognized leading &#x60;eq:&#x60; or &#x60;in:&#x60; selects that operator; any unknown operator-like prefix is an unsupported operator. Use explicit equality to escape a literal containing such a prefix, for example &#x60;eq:foo:bar&#x60;. A leading &#x60;$&#x60; is reserved for sentinels: &#x60;$empty&#x60; is accepted only where the matrix lists it, while &#x60;eq:$value&#x60; compares the literal string &#x60;$value&#x60;. An unknown bare &#x60;$...&#x60; value returns &#x60;INVALID_FILTER&#x60;. The &#x60;in:&#x60; syntax treats every comma as a value delimiter and provides no escaping for commas within a member. Use equality for a single comma-bearing literal; such a literal cannot be included as one member of a multi-value &#x60;in:&#x60; expression. An unknown operator, or an operator unsupported by the referenced field type, returns &#x60;UNSUPPORTED_FILTER_OPERATOR&#x60;. A field type with no filtering support returns &#x60;FIELD_NOT_FILTERABLE&#x60;.  Note: This two-level nesting pattern is not represented portably across OpenAPI generators. Consumers may need to construct the bracket-scoped parameter names explicitly.
     * @return DatabaseEntryListResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public DatabaseEntryListResponse getDatabaseEntries(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable String ifNoneMatch, @jakarta.annotation.Nullable String sort, @jakarta.annotation.Nullable Map<String, Object> filter) throws RestClientResponseException {
        ParameterizedTypeReference<DatabaseEntryListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseEntriesRequestCreation(id, limit, cursor, ifNoneMatch, sort, filter).body(localVarReturnType);
    }

    /**
     * Get entries for database
     * Returns the entries (rows) of a database, with optional filtering, sorting, and cursor-based pagination. Entry values are keyed by field ID; use Get fields for database (&#x60;GET /databases/{id}/fields&#x60;) to map field IDs to names.  Filtering is expressed with bracket-scoped query parameters keyed on field ID. The exact operators vary by field type and are documented on the &#x60;filter&#x60; parameter. Multiple filters are combined with AND. Unsupported operators and non-filterable fields return distinct structured &#x60;400&#x60; responses.  Pagination uses opaque, offset-based continuation tokens and is best effort while a database is changing. Concurrent inserts, deletes, or changes to a sort value can cause duplicate or omitted rows across pages. Restart from the first page when a consistent export is required.  Results are based on the database, not a particular view. A view&#39;s filters, sorting, grouping, and field visibility do not affect the response.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database entries are returned.
     * <p><b>304</b> - Returned without a body when &#x60;If-None-Match&#x60; matches the selected representation. A &#x60;304 Not Modified&#x60; means that the selected representation has not changed. It does not guarantee that a recent upstream write has finished propagating. A &#x60;304&#x60; for one endpoint, query, or page says nothing about any other representation.
     * <p><b>400</b> - Returned for invalid pagination, filtering, or sorting input. &#x60;INVALID_CURSOR&#x60; is limited to malformed or structurally invalid tokens; &#x60;UNSUPPORTED_CURSOR_VERSION&#x60; identifies a decoded unsupported version; and &#x60;CURSOR_QUERY_MISMATCH&#x60; identifies a well-formed cursor used with a different database, collection endpoint, filter, sort, or page size. &#x60;UNSUPPORTED_FILTER_OPERATOR&#x60; identifies either an unknown operator or one that the referenced field type does not support. Other possible codes are &#x60;INVALID_PAGE_LIMIT&#x60;, &#x60;INVALID_FILTER&#x60;, &#x60;FIELD_NOT_FILTERABLE&#x60;, &#x60;INVALID_SORT&#x60;, &#x60;UNSUPPORTED_SORT_MODIFIER&#x60;, and &#x60;FIELD_NOT_SORTABLE&#x60;.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned when an authenticated request is forbidden by an applicable app access or authorization policy. Only the HTTP status is part of the Databases contract.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database does not exist, cannot be returned, the feature is unavailable, or the caller lacks permission to view it. These cases are intentionally indistinguishable.
     * <p><b>413</b> - Returned with &#x60;DATABASE_TOO_LARGE&#x60; when the database exceeds a database-wide size limit evaluated before pagination or a serialized-response size limit. The error detail identifies the limit exceeded. Pagination, filtering, and a smaller limit do not bypass the database-wide limit.
     * <p><b>429</b> - Returned when the request is throttled by a service handling the request. This response does not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param limit Maximum number of results to return. The value must be a positive integer without a sign, decimal point, or leading zero. The default is 50 and the maximum is 250.
     * @param cursor Opaque, offset-based continuation token obtained from &#x60;_links.next&#x60; or the &#x60;Link&#x60; response header. A cursor is scoped to the database, collection endpoint, filters, sort, and page size that produced it. Reusing a well-formed cursor with any different query context returns &#x60;CURSOR_QUERY_MISMATCH&#x60;; malformed or structurally invalid cursors return &#x60;INVALID_CURSOR&#x60;, and a decoded but unsupported version returns &#x60;UNSUPPORTED_CURSOR_VERSION&#x60;.  Cursor versions remain decodable for at least 24 hours, but the API does not promise TTL-expiration detection. Cursors are continuation state, not caller-scoped credentials, and authorization is re-evaluated on every request. Their query-context fingerprint is unsigned and must not be treated as authentication or tamper protection.  Pagination is best effort under concurrent mutation. Inserts, deletes, or changes to sort values can cause duplicate or omitted rows; restart from the first page when a consistent export is required.
     * @param ifNoneMatch One or more entity tags previously returned for this exact request URL. A matching strong or weak validator returns &#x60;304&#x60; with no response body.
     * @param sort Used to sort the result by a single field ID. Prefix the field ID with &#x60;-&#x60; to sort in descending order. Text, number, checkbox, date, select, and hyperlink fields are sortable. Other field types return &#x60;FIELD_NOT_SORTABLE&#x60;. The &#x60;fieldId:modifier&#x60; form is reserved and returns &#x60;UNSUPPORTED_SORT_MODIFIER&#x60;.  Empty values sort after non-empty values in both directions. Text uses the projected &#x60;plain&#x60; value and fixed, locale-independent &#x60;en-US&#x60; collation with numeric comparison and upper-case before lower-case. Numbers compare numerically, checkboxes order &#x60;false&#x60; before &#x60;true&#x60;, and select values use configured option order. Date-only values compare chronologically; datetime values compare as absolute UTC instants. For hyperlinks, each link&#39;s key is its non-empty label or, when the label is absent or empty, its URL. A multi-link value uses the minimum link key under the same fixed string collation. AI Summary and all dependency-backed field types are not sortable.
     * @param filter Filters entries by field value. Bracket-scoped on field ID, for example &#x60;filter[fieldId]&#x3D;value&#x60;. The grammar forms are: - &#x60;filter[fieldId]&#x3D;value&#x60; (implicit equality) - &#x60;filter[fieldId]&#x3D;eq:value&#x60; (explicit equality) - &#x60;filter[fieldId]&#x3D;in:value1,value2&#x60; - &#x60;filter[fieldId]&#x3D;$empty&#x60; - &#x60;filter[fieldId][gte|lte|gt|lt]&#x3D;value&#x60; (date and number fields only)  The supported capability matrix is:  | Field type | Operators | | --- | --- | | &#x60;text&#x60; | &#x60;eq&#x60;, &#x60;$empty&#x60; | | &#x60;number&#x60; | &#x60;eq&#x60;, &#x60;in&#x60;, &#x60;gte&#x60;, &#x60;lte&#x60;, &#x60;gt&#x60;, &#x60;lt&#x60;, &#x60;$empty&#x60; | | &#x60;checkbox&#x60; | &#x60;eq&#x60; | | &#x60;date&#x60; | &#x60;eq&#x60;, &#x60;gte&#x60;, &#x60;lte&#x60;, &#x60;gt&#x60;, &#x60;lt&#x60;, &#x60;$empty&#x60; | | &#x60;select&#x60; | &#x60;eq&#x60;, &#x60;in&#x60;, &#x60;$empty&#x60; | | &#x60;user&#x60;, &#x60;pageLink&#x60;, &#x60;jiraIssue&#x60;, &#x60;entryLink&#x60; | &#x60;eq&#x60;, &#x60;in&#x60;, &#x60;$empty&#x60; | | &#x60;attachment&#x60; | &#x60;$empty&#x60; only | | all other field types | not filterable |  Bare equality and &#x60;eq:&#x60; use projected scalar identifiers; &#x60;in:&#x60; uses a comma-separated list of those identifiers. Text and reference-field values remain strings even when they resemble booleans, &#x60;null&#x60;, numbers, operators, or sentinels. Checkbox accepts only boolean equality, and an unset checkbox is treated as &#x60;false&#x60;. Date values must match the field&#39;s &#x60;includesTime&#x60; mode: &#x60;YYYY-MM-DD&#x60; for a date-only field, or an offset-bearing datetime for a datetime field. Number values are canonical finite decimals.  An initial &#x60;&lt;prefix&gt;:&#x60; is operator-like only when the colon is not immediately followed by &#x60;/&#x60;, so a URL such as &#x60;https://example.com&#x60; is an ordinary bare literal. A recognized leading &#x60;eq:&#x60; or &#x60;in:&#x60; selects that operator; any unknown operator-like prefix is an unsupported operator. Use explicit equality to escape a literal containing such a prefix, for example &#x60;eq:foo:bar&#x60;. A leading &#x60;$&#x60; is reserved for sentinels: &#x60;$empty&#x60; is accepted only where the matrix lists it, while &#x60;eq:$value&#x60; compares the literal string &#x60;$value&#x60;. An unknown bare &#x60;$...&#x60; value returns &#x60;INVALID_FILTER&#x60;. The &#x60;in:&#x60; syntax treats every comma as a value delimiter and provides no escaping for commas within a member. Use equality for a single comma-bearing literal; such a literal cannot be included as one member of a multi-value &#x60;in:&#x60; expression. An unknown operator, or an operator unsupported by the referenced field type, returns &#x60;UNSUPPORTED_FILTER_OPERATOR&#x60;. A field type with no filtering support returns &#x60;FIELD_NOT_FILTERABLE&#x60;.  Note: This two-level nesting pattern is not represented portably across OpenAPI generators. Consumers may need to construct the bracket-scoped parameter names explicitly.
     * @return ResponseEntity&lt;DatabaseEntryListResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<DatabaseEntryListResponse> getDatabaseEntriesWithHttpInfo(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable String ifNoneMatch, @jakarta.annotation.Nullable String sort, @jakarta.annotation.Nullable Map<String, Object> filter) throws RestClientResponseException {
        ParameterizedTypeReference<DatabaseEntryListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseEntriesRequestCreation(id, limit, cursor, ifNoneMatch, sort, filter).toEntity(localVarReturnType);
    }

    /**
     * Get entries for database
     * Returns the entries (rows) of a database, with optional filtering, sorting, and cursor-based pagination. Entry values are keyed by field ID; use Get fields for database (&#x60;GET /databases/{id}/fields&#x60;) to map field IDs to names.  Filtering is expressed with bracket-scoped query parameters keyed on field ID. The exact operators vary by field type and are documented on the &#x60;filter&#x60; parameter. Multiple filters are combined with AND. Unsupported operators and non-filterable fields return distinct structured &#x60;400&#x60; responses.  Pagination uses opaque, offset-based continuation tokens and is best effort while a database is changing. Concurrent inserts, deletes, or changes to a sort value can cause duplicate or omitted rows across pages. Restart from the first page when a consistent export is required.  Results are based on the database, not a particular view. A view&#39;s filters, sorting, grouping, and field visibility do not affect the response.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database entries are returned.
     * <p><b>304</b> - Returned without a body when &#x60;If-None-Match&#x60; matches the selected representation. A &#x60;304 Not Modified&#x60; means that the selected representation has not changed. It does not guarantee that a recent upstream write has finished propagating. A &#x60;304&#x60; for one endpoint, query, or page says nothing about any other representation.
     * <p><b>400</b> - Returned for invalid pagination, filtering, or sorting input. &#x60;INVALID_CURSOR&#x60; is limited to malformed or structurally invalid tokens; &#x60;UNSUPPORTED_CURSOR_VERSION&#x60; identifies a decoded unsupported version; and &#x60;CURSOR_QUERY_MISMATCH&#x60; identifies a well-formed cursor used with a different database, collection endpoint, filter, sort, or page size. &#x60;UNSUPPORTED_FILTER_OPERATOR&#x60; identifies either an unknown operator or one that the referenced field type does not support. Other possible codes are &#x60;INVALID_PAGE_LIMIT&#x60;, &#x60;INVALID_FILTER&#x60;, &#x60;FIELD_NOT_FILTERABLE&#x60;, &#x60;INVALID_SORT&#x60;, &#x60;UNSUPPORTED_SORT_MODIFIER&#x60;, and &#x60;FIELD_NOT_SORTABLE&#x60;.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned when an authenticated request is forbidden by an applicable app access or authorization policy. Only the HTTP status is part of the Databases contract.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database does not exist, cannot be returned, the feature is unavailable, or the caller lacks permission to view it. These cases are intentionally indistinguishable.
     * <p><b>413</b> - Returned with &#x60;DATABASE_TOO_LARGE&#x60; when the database exceeds a database-wide size limit evaluated before pagination or a serialized-response size limit. The error detail identifies the limit exceeded. Pagination, filtering, and a smaller limit do not bypass the database-wide limit.
     * <p><b>429</b> - Returned when the request is throttled by a service handling the request. This response does not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param limit Maximum number of results to return. The value must be a positive integer without a sign, decimal point, or leading zero. The default is 50 and the maximum is 250.
     * @param cursor Opaque, offset-based continuation token obtained from &#x60;_links.next&#x60; or the &#x60;Link&#x60; response header. A cursor is scoped to the database, collection endpoint, filters, sort, and page size that produced it. Reusing a well-formed cursor with any different query context returns &#x60;CURSOR_QUERY_MISMATCH&#x60;; malformed or structurally invalid cursors return &#x60;INVALID_CURSOR&#x60;, and a decoded but unsupported version returns &#x60;UNSUPPORTED_CURSOR_VERSION&#x60;.  Cursor versions remain decodable for at least 24 hours, but the API does not promise TTL-expiration detection. Cursors are continuation state, not caller-scoped credentials, and authorization is re-evaluated on every request. Their query-context fingerprint is unsigned and must not be treated as authentication or tamper protection.  Pagination is best effort under concurrent mutation. Inserts, deletes, or changes to sort values can cause duplicate or omitted rows; restart from the first page when a consistent export is required.
     * @param ifNoneMatch One or more entity tags previously returned for this exact request URL. A matching strong or weak validator returns &#x60;304&#x60; with no response body.
     * @param sort Used to sort the result by a single field ID. Prefix the field ID with &#x60;-&#x60; to sort in descending order. Text, number, checkbox, date, select, and hyperlink fields are sortable. Other field types return &#x60;FIELD_NOT_SORTABLE&#x60;. The &#x60;fieldId:modifier&#x60; form is reserved and returns &#x60;UNSUPPORTED_SORT_MODIFIER&#x60;.  Empty values sort after non-empty values in both directions. Text uses the projected &#x60;plain&#x60; value and fixed, locale-independent &#x60;en-US&#x60; collation with numeric comparison and upper-case before lower-case. Numbers compare numerically, checkboxes order &#x60;false&#x60; before &#x60;true&#x60;, and select values use configured option order. Date-only values compare chronologically; datetime values compare as absolute UTC instants. For hyperlinks, each link&#39;s key is its non-empty label or, when the label is absent or empty, its URL. A multi-link value uses the minimum link key under the same fixed string collation. AI Summary and all dependency-backed field types are not sortable.
     * @param filter Filters entries by field value. Bracket-scoped on field ID, for example &#x60;filter[fieldId]&#x3D;value&#x60;. The grammar forms are: - &#x60;filter[fieldId]&#x3D;value&#x60; (implicit equality) - &#x60;filter[fieldId]&#x3D;eq:value&#x60; (explicit equality) - &#x60;filter[fieldId]&#x3D;in:value1,value2&#x60; - &#x60;filter[fieldId]&#x3D;$empty&#x60; - &#x60;filter[fieldId][gte|lte|gt|lt]&#x3D;value&#x60; (date and number fields only)  The supported capability matrix is:  | Field type | Operators | | --- | --- | | &#x60;text&#x60; | &#x60;eq&#x60;, &#x60;$empty&#x60; | | &#x60;number&#x60; | &#x60;eq&#x60;, &#x60;in&#x60;, &#x60;gte&#x60;, &#x60;lte&#x60;, &#x60;gt&#x60;, &#x60;lt&#x60;, &#x60;$empty&#x60; | | &#x60;checkbox&#x60; | &#x60;eq&#x60; | | &#x60;date&#x60; | &#x60;eq&#x60;, &#x60;gte&#x60;, &#x60;lte&#x60;, &#x60;gt&#x60;, &#x60;lt&#x60;, &#x60;$empty&#x60; | | &#x60;select&#x60; | &#x60;eq&#x60;, &#x60;in&#x60;, &#x60;$empty&#x60; | | &#x60;user&#x60;, &#x60;pageLink&#x60;, &#x60;jiraIssue&#x60;, &#x60;entryLink&#x60; | &#x60;eq&#x60;, &#x60;in&#x60;, &#x60;$empty&#x60; | | &#x60;attachment&#x60; | &#x60;$empty&#x60; only | | all other field types | not filterable |  Bare equality and &#x60;eq:&#x60; use projected scalar identifiers; &#x60;in:&#x60; uses a comma-separated list of those identifiers. Text and reference-field values remain strings even when they resemble booleans, &#x60;null&#x60;, numbers, operators, or sentinels. Checkbox accepts only boolean equality, and an unset checkbox is treated as &#x60;false&#x60;. Date values must match the field&#39;s &#x60;includesTime&#x60; mode: &#x60;YYYY-MM-DD&#x60; for a date-only field, or an offset-bearing datetime for a datetime field. Number values are canonical finite decimals.  An initial &#x60;&lt;prefix&gt;:&#x60; is operator-like only when the colon is not immediately followed by &#x60;/&#x60;, so a URL such as &#x60;https://example.com&#x60; is an ordinary bare literal. A recognized leading &#x60;eq:&#x60; or &#x60;in:&#x60; selects that operator; any unknown operator-like prefix is an unsupported operator. Use explicit equality to escape a literal containing such a prefix, for example &#x60;eq:foo:bar&#x60;. A leading &#x60;$&#x60; is reserved for sentinels: &#x60;$empty&#x60; is accepted only where the matrix lists it, while &#x60;eq:$value&#x60; compares the literal string &#x60;$value&#x60;. An unknown bare &#x60;$...&#x60; value returns &#x60;INVALID_FILTER&#x60;. The &#x60;in:&#x60; syntax treats every comma as a value delimiter and provides no escaping for commas within a member. Use equality for a single comma-bearing literal; such a literal cannot be included as one member of a multi-value &#x60;in:&#x60; expression. An unknown operator, or an operator unsupported by the referenced field type, returns &#x60;UNSUPPORTED_FILTER_OPERATOR&#x60;. A field type with no filtering support returns &#x60;FIELD_NOT_FILTERABLE&#x60;.  Note: This two-level nesting pattern is not represented portably across OpenAPI generators. Consumers may need to construct the bracket-scoped parameter names explicitly.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getDatabaseEntriesWithResponseSpec(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable String ifNoneMatch, @jakarta.annotation.Nullable String sort, @jakarta.annotation.Nullable Map<String, Object> filter) throws RestClientResponseException {
        return getDatabaseEntriesRequestCreation(id, limit, cursor, ifNoneMatch, sort, filter);
    }

    /**
     * Get entry by id
     * Returns a single entry (row) from a database by ID.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database entry is returned.
     * <p><b>304</b> - Returned without a body when &#x60;If-None-Match&#x60; matches the selected representation. A &#x60;304 Not Modified&#x60; means that the selected representation has not changed. It does not guarantee that a recent upstream write has finished propagating. A &#x60;304&#x60; for one endpoint, query, or page says nothing about any other representation.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned when an authenticated request is forbidden by an applicable app access or authorization policy. Only the HTTP status is part of the Databases contract.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; for an unavailable or inaccessible database, or with &#x60;ENTRY_NOT_FOUND&#x60; when the entry does not exist in the database.
     * <p><b>413</b> - Returned with &#x60;DATABASE_TOO_LARGE&#x60; when the database exceeds a database-wide size limit evaluated before pagination or a serialized-response size limit. The error detail identifies the limit exceeded. Pagination, filtering, and a smaller limit do not bypass the database-wide limit.
     * <p><b>429</b> - Returned when the request is throttled by a service handling the request. This response does not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param entryId The ID of the entry to be returned.
     * @param ifNoneMatch One or more entity tags previously returned for this exact request URL. A matching strong or weak validator returns &#x60;304&#x60; with no response body.
     * @return DatabaseEntrySingleResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getDatabaseEntryByIdRequestCreation(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nonnull String entryId, @jakarta.annotation.Nullable String ifNoneMatch) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getDatabaseEntryById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'entryId' is set
        if (entryId == null) {
            throw new RestClientResponseException("Missing the required parameter 'entryId' when calling getDatabaseEntryById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);
        pathParams.put("entryId", entryId);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        if (ifNoneMatch != null) {
            headerParams.add("If-None-Match", apiClient.parameterToString(ifNoneMatch));
        }

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<DatabaseEntrySingleResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/entries/{entryId}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get entry by id
     * Returns a single entry (row) from a database by ID.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database entry is returned.
     * <p><b>304</b> - Returned without a body when &#x60;If-None-Match&#x60; matches the selected representation. A &#x60;304 Not Modified&#x60; means that the selected representation has not changed. It does not guarantee that a recent upstream write has finished propagating. A &#x60;304&#x60; for one endpoint, query, or page says nothing about any other representation.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned when an authenticated request is forbidden by an applicable app access or authorization policy. Only the HTTP status is part of the Databases contract.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; for an unavailable or inaccessible database, or with &#x60;ENTRY_NOT_FOUND&#x60; when the entry does not exist in the database.
     * <p><b>413</b> - Returned with &#x60;DATABASE_TOO_LARGE&#x60; when the database exceeds a database-wide size limit evaluated before pagination or a serialized-response size limit. The error detail identifies the limit exceeded. Pagination, filtering, and a smaller limit do not bypass the database-wide limit.
     * <p><b>429</b> - Returned when the request is throttled by a service handling the request. This response does not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param entryId The ID of the entry to be returned.
     * @param ifNoneMatch One or more entity tags previously returned for this exact request URL. A matching strong or weak validator returns &#x60;304&#x60; with no response body.
     * @return DatabaseEntrySingleResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public DatabaseEntrySingleResponse getDatabaseEntryById(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nonnull String entryId, @jakarta.annotation.Nullable String ifNoneMatch) throws RestClientResponseException {
        ParameterizedTypeReference<DatabaseEntrySingleResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseEntryByIdRequestCreation(id, entryId, ifNoneMatch).body(localVarReturnType);
    }

    /**
     * Get entry by id
     * Returns a single entry (row) from a database by ID.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database entry is returned.
     * <p><b>304</b> - Returned without a body when &#x60;If-None-Match&#x60; matches the selected representation. A &#x60;304 Not Modified&#x60; means that the selected representation has not changed. It does not guarantee that a recent upstream write has finished propagating. A &#x60;304&#x60; for one endpoint, query, or page says nothing about any other representation.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned when an authenticated request is forbidden by an applicable app access or authorization policy. Only the HTTP status is part of the Databases contract.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; for an unavailable or inaccessible database, or with &#x60;ENTRY_NOT_FOUND&#x60; when the entry does not exist in the database.
     * <p><b>413</b> - Returned with &#x60;DATABASE_TOO_LARGE&#x60; when the database exceeds a database-wide size limit evaluated before pagination or a serialized-response size limit. The error detail identifies the limit exceeded. Pagination, filtering, and a smaller limit do not bypass the database-wide limit.
     * <p><b>429</b> - Returned when the request is throttled by a service handling the request. This response does not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param entryId The ID of the entry to be returned.
     * @param ifNoneMatch One or more entity tags previously returned for this exact request URL. A matching strong or weak validator returns &#x60;304&#x60; with no response body.
     * @return ResponseEntity&lt;DatabaseEntrySingleResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<DatabaseEntrySingleResponse> getDatabaseEntryByIdWithHttpInfo(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nonnull String entryId, @jakarta.annotation.Nullable String ifNoneMatch) throws RestClientResponseException {
        ParameterizedTypeReference<DatabaseEntrySingleResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseEntryByIdRequestCreation(id, entryId, ifNoneMatch).toEntity(localVarReturnType);
    }

    /**
     * Get entry by id
     * Returns a single entry (row) from a database by ID.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database entry is returned.
     * <p><b>304</b> - Returned without a body when &#x60;If-None-Match&#x60; matches the selected representation. A &#x60;304 Not Modified&#x60; means that the selected representation has not changed. It does not guarantee that a recent upstream write has finished propagating. A &#x60;304&#x60; for one endpoint, query, or page says nothing about any other representation.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned when an authenticated request is forbidden by an applicable app access or authorization policy. Only the HTTP status is part of the Databases contract.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; for an unavailable or inaccessible database, or with &#x60;ENTRY_NOT_FOUND&#x60; when the entry does not exist in the database.
     * <p><b>413</b> - Returned with &#x60;DATABASE_TOO_LARGE&#x60; when the database exceeds a database-wide size limit evaluated before pagination or a serialized-response size limit. The error detail identifies the limit exceeded. Pagination, filtering, and a smaller limit do not bypass the database-wide limit.
     * <p><b>429</b> - Returned when the request is throttled by a service handling the request. This response does not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param entryId The ID of the entry to be returned.
     * @param ifNoneMatch One or more entity tags previously returned for this exact request URL. A matching strong or weak validator returns &#x60;304&#x60; with no response body.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getDatabaseEntryByIdWithResponseSpec(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nonnull String entryId, @jakarta.annotation.Nullable String ifNoneMatch) throws RestClientResponseException {
        return getDatabaseEntryByIdRequestCreation(id, entryId, ifNoneMatch);
    }

    /**
     * Get fields for database
     * Returns the field definitions (schema) for a database, ordered by the user-defined column order, using cursor-based pagination.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database fields are returned.
     * <p><b>304</b> - Returned without a body when &#x60;If-None-Match&#x60; matches the selected representation. A &#x60;304 Not Modified&#x60; means that the selected representation has not changed. It does not guarantee that a recent upstream write has finished propagating. A &#x60;304&#x60; for one endpoint, query, or page says nothing about any other representation.
     * <p><b>400</b> - Returned for invalid pagination input. &#x60;INVALID_CURSOR&#x60; means the token is malformed or structurally invalid. &#x60;UNSUPPORTED_CURSOR_VERSION&#x60; means it decoded successfully but uses an unsupported version. &#x60;CURSOR_QUERY_MISMATCH&#x60; means a well-formed cursor was issued for a different database, collection endpoint, filter, sort, or page size. &#x60;INVALID_PAGE_LIMIT&#x60; means &#x60;limit&#x60; is outside the documented syntax or range. Restart from the first page after a query-context mismatch.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned when an authenticated request is forbidden by an applicable app access or authorization policy. Only the HTTP status is part of the Databases contract.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database does not exist, cannot be returned, the feature is unavailable, or the caller lacks permission to view it. These cases are intentionally indistinguishable.
     * <p><b>413</b> - Returned with &#x60;DATABASE_TOO_LARGE&#x60; when the database exceeds a database-wide size limit evaluated before pagination or a serialized-response size limit. The error detail identifies the limit exceeded. Pagination, filtering, and a smaller limit do not bypass the database-wide limit.
     * <p><b>429</b> - Returned when the request is throttled by a service handling the request. This response does not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param limit Maximum number of results to return. The value must be a positive integer without a sign, decimal point, or leading zero. The default is 50 and the maximum is 250.
     * @param cursor Opaque, offset-based continuation token obtained from &#x60;_links.next&#x60; or the &#x60;Link&#x60; response header. A cursor is scoped to the database, collection endpoint, filters, sort, and page size that produced it. Reusing a well-formed cursor with any different query context returns &#x60;CURSOR_QUERY_MISMATCH&#x60;; malformed or structurally invalid cursors return &#x60;INVALID_CURSOR&#x60;, and a decoded but unsupported version returns &#x60;UNSUPPORTED_CURSOR_VERSION&#x60;.  Cursor versions remain decodable for at least 24 hours, but the API does not promise TTL-expiration detection. Cursors are continuation state, not caller-scoped credentials, and authorization is re-evaluated on every request. Their query-context fingerprint is unsigned and must not be treated as authentication or tamper protection.  Pagination is best effort under concurrent mutation. Inserts, deletes, or changes to sort values can cause duplicate or omitted rows; restart from the first page when a consistent export is required.
     * @param ifNoneMatch One or more entity tags previously returned for this exact request URL. A matching strong or weak validator returns &#x60;304&#x60; with no response body.
     * @return DatabaseFieldListResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getDatabaseFieldsRequestCreation(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable String ifNoneMatch) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getDatabaseFields", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));

        if (ifNoneMatch != null) {
            headerParams.add("If-None-Match", apiClient.parameterToString(ifNoneMatch));
        }

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<DatabaseFieldListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/fields", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get fields for database
     * Returns the field definitions (schema) for a database, ordered by the user-defined column order, using cursor-based pagination.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database fields are returned.
     * <p><b>304</b> - Returned without a body when &#x60;If-None-Match&#x60; matches the selected representation. A &#x60;304 Not Modified&#x60; means that the selected representation has not changed. It does not guarantee that a recent upstream write has finished propagating. A &#x60;304&#x60; for one endpoint, query, or page says nothing about any other representation.
     * <p><b>400</b> - Returned for invalid pagination input. &#x60;INVALID_CURSOR&#x60; means the token is malformed or structurally invalid. &#x60;UNSUPPORTED_CURSOR_VERSION&#x60; means it decoded successfully but uses an unsupported version. &#x60;CURSOR_QUERY_MISMATCH&#x60; means a well-formed cursor was issued for a different database, collection endpoint, filter, sort, or page size. &#x60;INVALID_PAGE_LIMIT&#x60; means &#x60;limit&#x60; is outside the documented syntax or range. Restart from the first page after a query-context mismatch.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned when an authenticated request is forbidden by an applicable app access or authorization policy. Only the HTTP status is part of the Databases contract.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database does not exist, cannot be returned, the feature is unavailable, or the caller lacks permission to view it. These cases are intentionally indistinguishable.
     * <p><b>413</b> - Returned with &#x60;DATABASE_TOO_LARGE&#x60; when the database exceeds a database-wide size limit evaluated before pagination or a serialized-response size limit. The error detail identifies the limit exceeded. Pagination, filtering, and a smaller limit do not bypass the database-wide limit.
     * <p><b>429</b> - Returned when the request is throttled by a service handling the request. This response does not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param limit Maximum number of results to return. The value must be a positive integer without a sign, decimal point, or leading zero. The default is 50 and the maximum is 250.
     * @param cursor Opaque, offset-based continuation token obtained from &#x60;_links.next&#x60; or the &#x60;Link&#x60; response header. A cursor is scoped to the database, collection endpoint, filters, sort, and page size that produced it. Reusing a well-formed cursor with any different query context returns &#x60;CURSOR_QUERY_MISMATCH&#x60;; malformed or structurally invalid cursors return &#x60;INVALID_CURSOR&#x60;, and a decoded but unsupported version returns &#x60;UNSUPPORTED_CURSOR_VERSION&#x60;.  Cursor versions remain decodable for at least 24 hours, but the API does not promise TTL-expiration detection. Cursors are continuation state, not caller-scoped credentials, and authorization is re-evaluated on every request. Their query-context fingerprint is unsigned and must not be treated as authentication or tamper protection.  Pagination is best effort under concurrent mutation. Inserts, deletes, or changes to sort values can cause duplicate or omitted rows; restart from the first page when a consistent export is required.
     * @param ifNoneMatch One or more entity tags previously returned for this exact request URL. A matching strong or weak validator returns &#x60;304&#x60; with no response body.
     * @return DatabaseFieldListResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public DatabaseFieldListResponse getDatabaseFields(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable String ifNoneMatch) throws RestClientResponseException {
        ParameterizedTypeReference<DatabaseFieldListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseFieldsRequestCreation(id, limit, cursor, ifNoneMatch).body(localVarReturnType);
    }

    /**
     * Get fields for database
     * Returns the field definitions (schema) for a database, ordered by the user-defined column order, using cursor-based pagination.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database fields are returned.
     * <p><b>304</b> - Returned without a body when &#x60;If-None-Match&#x60; matches the selected representation. A &#x60;304 Not Modified&#x60; means that the selected representation has not changed. It does not guarantee that a recent upstream write has finished propagating. A &#x60;304&#x60; for one endpoint, query, or page says nothing about any other representation.
     * <p><b>400</b> - Returned for invalid pagination input. &#x60;INVALID_CURSOR&#x60; means the token is malformed or structurally invalid. &#x60;UNSUPPORTED_CURSOR_VERSION&#x60; means it decoded successfully but uses an unsupported version. &#x60;CURSOR_QUERY_MISMATCH&#x60; means a well-formed cursor was issued for a different database, collection endpoint, filter, sort, or page size. &#x60;INVALID_PAGE_LIMIT&#x60; means &#x60;limit&#x60; is outside the documented syntax or range. Restart from the first page after a query-context mismatch.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned when an authenticated request is forbidden by an applicable app access or authorization policy. Only the HTTP status is part of the Databases contract.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database does not exist, cannot be returned, the feature is unavailable, or the caller lacks permission to view it. These cases are intentionally indistinguishable.
     * <p><b>413</b> - Returned with &#x60;DATABASE_TOO_LARGE&#x60; when the database exceeds a database-wide size limit evaluated before pagination or a serialized-response size limit. The error detail identifies the limit exceeded. Pagination, filtering, and a smaller limit do not bypass the database-wide limit.
     * <p><b>429</b> - Returned when the request is throttled by a service handling the request. This response does not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param limit Maximum number of results to return. The value must be a positive integer without a sign, decimal point, or leading zero. The default is 50 and the maximum is 250.
     * @param cursor Opaque, offset-based continuation token obtained from &#x60;_links.next&#x60; or the &#x60;Link&#x60; response header. A cursor is scoped to the database, collection endpoint, filters, sort, and page size that produced it. Reusing a well-formed cursor with any different query context returns &#x60;CURSOR_QUERY_MISMATCH&#x60;; malformed or structurally invalid cursors return &#x60;INVALID_CURSOR&#x60;, and a decoded but unsupported version returns &#x60;UNSUPPORTED_CURSOR_VERSION&#x60;.  Cursor versions remain decodable for at least 24 hours, but the API does not promise TTL-expiration detection. Cursors are continuation state, not caller-scoped credentials, and authorization is re-evaluated on every request. Their query-context fingerprint is unsigned and must not be treated as authentication or tamper protection.  Pagination is best effort under concurrent mutation. Inserts, deletes, or changes to sort values can cause duplicate or omitted rows; restart from the first page when a consistent export is required.
     * @param ifNoneMatch One or more entity tags previously returned for this exact request URL. A matching strong or weak validator returns &#x60;304&#x60; with no response body.
     * @return ResponseEntity&lt;DatabaseFieldListResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<DatabaseFieldListResponse> getDatabaseFieldsWithHttpInfo(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable String ifNoneMatch) throws RestClientResponseException {
        ParameterizedTypeReference<DatabaseFieldListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseFieldsRequestCreation(id, limit, cursor, ifNoneMatch).toEntity(localVarReturnType);
    }

    /**
     * Get fields for database
     * Returns the field definitions (schema) for a database, ordered by the user-defined column order, using cursor-based pagination.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database fields are returned.
     * <p><b>304</b> - Returned without a body when &#x60;If-None-Match&#x60; matches the selected representation. A &#x60;304 Not Modified&#x60; means that the selected representation has not changed. It does not guarantee that a recent upstream write has finished propagating. A &#x60;304&#x60; for one endpoint, query, or page says nothing about any other representation.
     * <p><b>400</b> - Returned for invalid pagination input. &#x60;INVALID_CURSOR&#x60; means the token is malformed or structurally invalid. &#x60;UNSUPPORTED_CURSOR_VERSION&#x60; means it decoded successfully but uses an unsupported version. &#x60;CURSOR_QUERY_MISMATCH&#x60; means a well-formed cursor was issued for a different database, collection endpoint, filter, sort, or page size. &#x60;INVALID_PAGE_LIMIT&#x60; means &#x60;limit&#x60; is outside the documented syntax or range. Restart from the first page after a query-context mismatch.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned when an authenticated request is forbidden by an applicable app access or authorization policy. Only the HTTP status is part of the Databases contract.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database does not exist, cannot be returned, the feature is unavailable, or the caller lacks permission to view it. These cases are intentionally indistinguishable.
     * <p><b>413</b> - Returned with &#x60;DATABASE_TOO_LARGE&#x60; when the database exceeds a database-wide size limit evaluated before pagination or a serialized-response size limit. The error detail identifies the limit exceeded. Pagination, filtering, and a smaller limit do not bypass the database-wide limit.
     * <p><b>429</b> - Returned when the request is throttled by a service handling the request. This response does not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param limit Maximum number of results to return. The value must be a positive integer without a sign, decimal point, or leading zero. The default is 50 and the maximum is 250.
     * @param cursor Opaque, offset-based continuation token obtained from &#x60;_links.next&#x60; or the &#x60;Link&#x60; response header. A cursor is scoped to the database, collection endpoint, filters, sort, and page size that produced it. Reusing a well-formed cursor with any different query context returns &#x60;CURSOR_QUERY_MISMATCH&#x60;; malformed or structurally invalid cursors return &#x60;INVALID_CURSOR&#x60;, and a decoded but unsupported version returns &#x60;UNSUPPORTED_CURSOR_VERSION&#x60;.  Cursor versions remain decodable for at least 24 hours, but the API does not promise TTL-expiration detection. Cursors are continuation state, not caller-scoped credentials, and authorization is re-evaluated on every request. Their query-context fingerprint is unsigned and must not be treated as authentication or tamper protection.  Pagination is best effort under concurrent mutation. Inserts, deletes, or changes to sort values can cause duplicate or omitted rows; restart from the first page when a consistent export is required.
     * @param ifNoneMatch One or more entity tags previously returned for this exact request URL. A matching strong or weak validator returns &#x60;304&#x60; with no response body.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getDatabaseFieldsWithResponseSpec(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable String ifNoneMatch) throws RestClientResponseException {
        return getDatabaseFieldsRequestCreation(id, limit, cursor, ifNoneMatch);
    }

    /**
     * Get views for database
     * Returns the views defined on a database using cursor-based pagination. Only view IDs, names, and types are returned; view configuration is not exposed.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database views are returned.
     * <p><b>304</b> - Returned without a body when &#x60;If-None-Match&#x60; matches the selected representation. A &#x60;304 Not Modified&#x60; means that the selected representation has not changed. It does not guarantee that a recent upstream write has finished propagating. A &#x60;304&#x60; for one endpoint, query, or page says nothing about any other representation.
     * <p><b>400</b> - Returned for invalid pagination input. &#x60;INVALID_CURSOR&#x60; means the token is malformed or structurally invalid. &#x60;UNSUPPORTED_CURSOR_VERSION&#x60; means it decoded successfully but uses an unsupported version. &#x60;CURSOR_QUERY_MISMATCH&#x60; means a well-formed cursor was issued for a different database, collection endpoint, filter, sort, or page size. &#x60;INVALID_PAGE_LIMIT&#x60; means &#x60;limit&#x60; is outside the documented syntax or range. Restart from the first page after a query-context mismatch.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned when an authenticated request is forbidden by an applicable app access or authorization policy. Only the HTTP status is part of the Databases contract.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database does not exist, cannot be returned, the feature is unavailable, or the caller lacks permission to view it. These cases are intentionally indistinguishable.
     * <p><b>413</b> - Returned with &#x60;DATABASE_TOO_LARGE&#x60; when the database exceeds a database-wide size limit evaluated before pagination or a serialized-response size limit. The error detail identifies the limit exceeded. Pagination, filtering, and a smaller limit do not bypass the database-wide limit.
     * <p><b>429</b> - Returned when the request is throttled by a service handling the request. This response does not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param limit Maximum number of results to return. The value must be a positive integer without a sign, decimal point, or leading zero. The default is 50 and the maximum is 250.
     * @param cursor Opaque, offset-based continuation token obtained from &#x60;_links.next&#x60; or the &#x60;Link&#x60; response header. A cursor is scoped to the database, collection endpoint, filters, sort, and page size that produced it. Reusing a well-formed cursor with any different query context returns &#x60;CURSOR_QUERY_MISMATCH&#x60;; malformed or structurally invalid cursors return &#x60;INVALID_CURSOR&#x60;, and a decoded but unsupported version returns &#x60;UNSUPPORTED_CURSOR_VERSION&#x60;.  Cursor versions remain decodable for at least 24 hours, but the API does not promise TTL-expiration detection. Cursors are continuation state, not caller-scoped credentials, and authorization is re-evaluated on every request. Their query-context fingerprint is unsigned and must not be treated as authentication or tamper protection.  Pagination is best effort under concurrent mutation. Inserts, deletes, or changes to sort values can cause duplicate or omitted rows; restart from the first page when a consistent export is required.
     * @param ifNoneMatch One or more entity tags previously returned for this exact request URL. A matching strong or weak validator returns &#x60;304&#x60; with no response body.
     * @return DatabaseViewListResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getDatabaseViewsRequestCreation(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable String ifNoneMatch) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getDatabaseViews", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));

        if (ifNoneMatch != null) {
            headerParams.add("If-None-Match", apiClient.parameterToString(ifNoneMatch));
        }

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<DatabaseViewListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/views", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get views for database
     * Returns the views defined on a database using cursor-based pagination. Only view IDs, names, and types are returned; view configuration is not exposed.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database views are returned.
     * <p><b>304</b> - Returned without a body when &#x60;If-None-Match&#x60; matches the selected representation. A &#x60;304 Not Modified&#x60; means that the selected representation has not changed. It does not guarantee that a recent upstream write has finished propagating. A &#x60;304&#x60; for one endpoint, query, or page says nothing about any other representation.
     * <p><b>400</b> - Returned for invalid pagination input. &#x60;INVALID_CURSOR&#x60; means the token is malformed or structurally invalid. &#x60;UNSUPPORTED_CURSOR_VERSION&#x60; means it decoded successfully but uses an unsupported version. &#x60;CURSOR_QUERY_MISMATCH&#x60; means a well-formed cursor was issued for a different database, collection endpoint, filter, sort, or page size. &#x60;INVALID_PAGE_LIMIT&#x60; means &#x60;limit&#x60; is outside the documented syntax or range. Restart from the first page after a query-context mismatch.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned when an authenticated request is forbidden by an applicable app access or authorization policy. Only the HTTP status is part of the Databases contract.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database does not exist, cannot be returned, the feature is unavailable, or the caller lacks permission to view it. These cases are intentionally indistinguishable.
     * <p><b>413</b> - Returned with &#x60;DATABASE_TOO_LARGE&#x60; when the database exceeds a database-wide size limit evaluated before pagination or a serialized-response size limit. The error detail identifies the limit exceeded. Pagination, filtering, and a smaller limit do not bypass the database-wide limit.
     * <p><b>429</b> - Returned when the request is throttled by a service handling the request. This response does not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param limit Maximum number of results to return. The value must be a positive integer without a sign, decimal point, or leading zero. The default is 50 and the maximum is 250.
     * @param cursor Opaque, offset-based continuation token obtained from &#x60;_links.next&#x60; or the &#x60;Link&#x60; response header. A cursor is scoped to the database, collection endpoint, filters, sort, and page size that produced it. Reusing a well-formed cursor with any different query context returns &#x60;CURSOR_QUERY_MISMATCH&#x60;; malformed or structurally invalid cursors return &#x60;INVALID_CURSOR&#x60;, and a decoded but unsupported version returns &#x60;UNSUPPORTED_CURSOR_VERSION&#x60;.  Cursor versions remain decodable for at least 24 hours, but the API does not promise TTL-expiration detection. Cursors are continuation state, not caller-scoped credentials, and authorization is re-evaluated on every request. Their query-context fingerprint is unsigned and must not be treated as authentication or tamper protection.  Pagination is best effort under concurrent mutation. Inserts, deletes, or changes to sort values can cause duplicate or omitted rows; restart from the first page when a consistent export is required.
     * @param ifNoneMatch One or more entity tags previously returned for this exact request URL. A matching strong or weak validator returns &#x60;304&#x60; with no response body.
     * @return DatabaseViewListResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public DatabaseViewListResponse getDatabaseViews(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable String ifNoneMatch) throws RestClientResponseException {
        ParameterizedTypeReference<DatabaseViewListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseViewsRequestCreation(id, limit, cursor, ifNoneMatch).body(localVarReturnType);
    }

    /**
     * Get views for database
     * Returns the views defined on a database using cursor-based pagination. Only view IDs, names, and types are returned; view configuration is not exposed.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database views are returned.
     * <p><b>304</b> - Returned without a body when &#x60;If-None-Match&#x60; matches the selected representation. A &#x60;304 Not Modified&#x60; means that the selected representation has not changed. It does not guarantee that a recent upstream write has finished propagating. A &#x60;304&#x60; for one endpoint, query, or page says nothing about any other representation.
     * <p><b>400</b> - Returned for invalid pagination input. &#x60;INVALID_CURSOR&#x60; means the token is malformed or structurally invalid. &#x60;UNSUPPORTED_CURSOR_VERSION&#x60; means it decoded successfully but uses an unsupported version. &#x60;CURSOR_QUERY_MISMATCH&#x60; means a well-formed cursor was issued for a different database, collection endpoint, filter, sort, or page size. &#x60;INVALID_PAGE_LIMIT&#x60; means &#x60;limit&#x60; is outside the documented syntax or range. Restart from the first page after a query-context mismatch.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned when an authenticated request is forbidden by an applicable app access or authorization policy. Only the HTTP status is part of the Databases contract.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database does not exist, cannot be returned, the feature is unavailable, or the caller lacks permission to view it. These cases are intentionally indistinguishable.
     * <p><b>413</b> - Returned with &#x60;DATABASE_TOO_LARGE&#x60; when the database exceeds a database-wide size limit evaluated before pagination or a serialized-response size limit. The error detail identifies the limit exceeded. Pagination, filtering, and a smaller limit do not bypass the database-wide limit.
     * <p><b>429</b> - Returned when the request is throttled by a service handling the request. This response does not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param limit Maximum number of results to return. The value must be a positive integer without a sign, decimal point, or leading zero. The default is 50 and the maximum is 250.
     * @param cursor Opaque, offset-based continuation token obtained from &#x60;_links.next&#x60; or the &#x60;Link&#x60; response header. A cursor is scoped to the database, collection endpoint, filters, sort, and page size that produced it. Reusing a well-formed cursor with any different query context returns &#x60;CURSOR_QUERY_MISMATCH&#x60;; malformed or structurally invalid cursors return &#x60;INVALID_CURSOR&#x60;, and a decoded but unsupported version returns &#x60;UNSUPPORTED_CURSOR_VERSION&#x60;.  Cursor versions remain decodable for at least 24 hours, but the API does not promise TTL-expiration detection. Cursors are continuation state, not caller-scoped credentials, and authorization is re-evaluated on every request. Their query-context fingerprint is unsigned and must not be treated as authentication or tamper protection.  Pagination is best effort under concurrent mutation. Inserts, deletes, or changes to sort values can cause duplicate or omitted rows; restart from the first page when a consistent export is required.
     * @param ifNoneMatch One or more entity tags previously returned for this exact request URL. A matching strong or weak validator returns &#x60;304&#x60; with no response body.
     * @return ResponseEntity&lt;DatabaseViewListResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<DatabaseViewListResponse> getDatabaseViewsWithHttpInfo(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable String ifNoneMatch) throws RestClientResponseException {
        ParameterizedTypeReference<DatabaseViewListResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getDatabaseViewsRequestCreation(id, limit, cursor, ifNoneMatch).toEntity(localVarReturnType);
    }

    /**
     * Get views for database
     * Returns the views defined on a database using cursor-based pagination. Only view IDs, names, and types are returned; view configuration is not exposed.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the database and its corresponding space.
     * <p><b>200</b> - Returned if the requested database views are returned.
     * <p><b>304</b> - Returned without a body when &#x60;If-None-Match&#x60; matches the selected representation. A &#x60;304 Not Modified&#x60; means that the selected representation has not changed. It does not guarantee that a recent upstream write has finished propagating. A &#x60;304&#x60; for one endpoint, query, or page says nothing about any other representation.
     * <p><b>400</b> - Returned for invalid pagination input. &#x60;INVALID_CURSOR&#x60; means the token is malformed or structurally invalid. &#x60;UNSUPPORTED_CURSOR_VERSION&#x60; means it decoded successfully but uses an unsupported version. &#x60;CURSOR_QUERY_MISMATCH&#x60; means a well-formed cursor was issued for a different database, collection endpoint, filter, sort, or page size. &#x60;INVALID_PAGE_LIMIT&#x60; means &#x60;limit&#x60; is outside the documented syntax or range. Restart from the first page after a query-context mismatch.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned when an authenticated request is forbidden by an applicable app access or authorization policy. Only the HTTP status is part of the Databases contract.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database does not exist, cannot be returned, the feature is unavailable, or the caller lacks permission to view it. These cases are intentionally indistinguishable.
     * <p><b>413</b> - Returned with &#x60;DATABASE_TOO_LARGE&#x60; when the database exceeds a database-wide size limit evaluated before pagination or a serialized-response size limit. The error detail identifies the limit exceeded. Pagination, filtering, and a smaller limit do not bypass the database-wide limit.
     * <p><b>429</b> - Returned when the request is throttled by a service handling the request. This response does not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param limit Maximum number of results to return. The value must be a positive integer without a sign, decimal point, or leading zero. The default is 50 and the maximum is 250.
     * @param cursor Opaque, offset-based continuation token obtained from &#x60;_links.next&#x60; or the &#x60;Link&#x60; response header. A cursor is scoped to the database, collection endpoint, filters, sort, and page size that produced it. Reusing a well-formed cursor with any different query context returns &#x60;CURSOR_QUERY_MISMATCH&#x60;; malformed or structurally invalid cursors return &#x60;INVALID_CURSOR&#x60;, and a decoded but unsupported version returns &#x60;UNSUPPORTED_CURSOR_VERSION&#x60;.  Cursor versions remain decodable for at least 24 hours, but the API does not promise TTL-expiration detection. Cursors are continuation state, not caller-scoped credentials, and authorization is re-evaluated on every request. Their query-context fingerprint is unsigned and must not be treated as authentication or tamper protection.  Pagination is best effort under concurrent mutation. Inserts, deletes, or changes to sort values can cause duplicate or omitted rows; restart from the first page when a consistent export is required.
     * @param ifNoneMatch One or more entity tags previously returned for this exact request URL. A matching strong or weak validator returns &#x60;304&#x60; with no response body.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getDatabaseViewsWithResponseSpec(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nullable Integer limit, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable String ifNoneMatch) throws RestClientResponseException {
        return getDatabaseViewsRequestCreation(id, limit, cursor, ifNoneMatch);
    }

    /**
     * Update entries for database
     * &gt; **Early access:** Entry writes are available only on enrolled Confluence &gt; sites. Other sites return &#x60;403 FEATURE_NOT_ENABLED&#x60;. OAuth scopes alone &gt; don&#39;t enable access.  Updates entries (rows) in a database. Each entry supplies its ID and values keyed by field ID; use Get fields for database (&#x60;GET /databases/{id}/fields&#x60;) to map field IDs to names and select options. Text, number, checkbox, date, and select fields are writable.  Supplied values replace the corresponding cell values, including the complete selection for select fields. Omitted fields remain unchanged; explicit clears remove values without reapplying defaults. The batch is validated and saved as a single operation; validation failures do not persist partial results. Success returns entry IDs and zero-based request indexes.  These operations don&#39;t deduplicate requests or replay saved responses. Retrying can overwrite intervening edits. After &#x60;WRITE_OUTCOME_UNKNOWN&#x60;, a gateway failure, or a lost response, the write may have saved. Reconcile before deciding to retry.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff. An immediate read cannot prove that a write failed.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view and edit the database and view its corresponding space.
     * <p><b>200</b> - Returned if the database entries are successfully updated.
     * <p><b>400</b> - Returned with &#x60;INVALID_REQUEST&#x60; for a malformed request body or an invalid entry or field UUID, &#x60;INVALID_ENTRY_COUNT&#x60; for an empty batch or more than 100 entries, &#x60;INVALID_FIELD_VALUE&#x60; for an invalid value or a field-type mismatch, &#x60;UNKNOWN_FIELD&#x60; for an unknown field UUID, &#x60;FIELD_NOT_WRITABLE&#x60; for an unsupported field type, or &#x60;DUPLICATE_ENTRY_ID&#x60; for repeated PATCH entry IDs. Unknown object properties and read-only value metadata are rejected. &#x60;If-Match&#x60; and &#x60;If-None-Match&#x60; return &#x60;UNSUPPORTED_PRECONDITION&#x60;.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned with &#x60;FEATURE_NOT_ENABLED&#x60; when an authenticated request to &#x60;POST /databases/{id}/entries&#x60; or &#x60;PATCH /databases/{id}/entries&#x60; is made from a site where the Database Write API is not enabled. The response is the same regardless of whether the database exists.  Early access—participating sites only. OAuth scopes alone do not enable access to these Write operations.  App access or authorization policies can also return 403; those platform responses do not guarantee a Databases error envelope.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database is unavailable or the caller lacks view or edit permission. These cases are intentionally indistinguishable. PATCH returns &#x60;ENTRY_NOT_FOUND&#x60; when a target entry does not exist in an accessible database.
     * <p><b>413</b> - Returned with &#x60;REQUEST_TOO_LARGE&#x60; when the request body exceeds 5 MiB (5,242,880 bytes), another write-processing size budget is exceeded, or the prepared response is too large. Reducing the request body or batch size may help.  &#x60;DATABASE_TOO_LARGE&#x60; means the existing database exceeds the stored-snapshot size limit. Splitting the batch does not bypass this limit. Neither error saves changes from the request.
     * <p><b>415</b> - Returned when the request Content-Type is not application/json.
     * <p><b>429</b> - Returned with &#x60;ADMISSION_LIMIT_EXCEEDED&#x60; when too many concurrent entry write requests are in progress. The request is rejected before any changes are saved. Honor &#x60;Retry-After&#x60; when supplied and retry with backoff.  Other services handling the request can also throttle it. Those responses do not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>500</b> - Returned with &#x60;WRITE_FAILED&#x60; when execution fails before saving, or &#x60;RESPONSE_VALIDATION_FAILED&#x60; when the server-generated response fails schema validation before persistence. Neither error saves changes from the request.  &#x60;WRITE_OUTCOME_UNKNOWN&#x60; indicates that persistence cannot be confirmed or a reliable success response cannot be returned. An unknown outcome does not mean the write failed. Retrying POST can create duplicate entries; retrying PATCH can overwrite intervening edits. Reconcile before deciding to retry. Reads may be stale and do not provide immediate proof of failure.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.  If a request times out and you cannot confirm the outcome, check the database before retrying. Retrying POST can create duplicate rows, and retrying PATCH can overwrite newer edits. Reads may be stale, so an immediate GET does not prove that the write failed.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param databaseUpdateEntriesRequest The databaseUpdateEntriesRequest parameter
     * @return DatabaseEntryWriteResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateDatabaseEntriesRequestCreation(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nonnull DatabaseUpdateEntriesRequest databaseUpdateEntriesRequest) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling updateDatabaseEntries", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'databaseUpdateEntriesRequest' is set
        if (databaseUpdateEntriesRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'databaseUpdateEntriesRequest' when calling updateDatabaseEntries", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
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
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<DatabaseEntryWriteResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/databases/{id}/entries", HttpMethod.PATCH, pathParams, localVarQueryParams, databaseUpdateEntriesRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update entries for database
     * &gt; **Early access:** Entry writes are available only on enrolled Confluence &gt; sites. Other sites return &#x60;403 FEATURE_NOT_ENABLED&#x60;. OAuth scopes alone &gt; don&#39;t enable access.  Updates entries (rows) in a database. Each entry supplies its ID and values keyed by field ID; use Get fields for database (&#x60;GET /databases/{id}/fields&#x60;) to map field IDs to names and select options. Text, number, checkbox, date, and select fields are writable.  Supplied values replace the corresponding cell values, including the complete selection for select fields. Omitted fields remain unchanged; explicit clears remove values without reapplying defaults. The batch is validated and saved as a single operation; validation failures do not persist partial results. Success returns entry IDs and zero-based request indexes.  These operations don&#39;t deduplicate requests or replay saved responses. Retrying can overwrite intervening edits. After &#x60;WRITE_OUTCOME_UNKNOWN&#x60;, a gateway failure, or a lost response, the write may have saved. Reconcile before deciding to retry.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff. An immediate read cannot prove that a write failed.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view and edit the database and view its corresponding space.
     * <p><b>200</b> - Returned if the database entries are successfully updated.
     * <p><b>400</b> - Returned with &#x60;INVALID_REQUEST&#x60; for a malformed request body or an invalid entry or field UUID, &#x60;INVALID_ENTRY_COUNT&#x60; for an empty batch or more than 100 entries, &#x60;INVALID_FIELD_VALUE&#x60; for an invalid value or a field-type mismatch, &#x60;UNKNOWN_FIELD&#x60; for an unknown field UUID, &#x60;FIELD_NOT_WRITABLE&#x60; for an unsupported field type, or &#x60;DUPLICATE_ENTRY_ID&#x60; for repeated PATCH entry IDs. Unknown object properties and read-only value metadata are rejected. &#x60;If-Match&#x60; and &#x60;If-None-Match&#x60; return &#x60;UNSUPPORTED_PRECONDITION&#x60;.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned with &#x60;FEATURE_NOT_ENABLED&#x60; when an authenticated request to &#x60;POST /databases/{id}/entries&#x60; or &#x60;PATCH /databases/{id}/entries&#x60; is made from a site where the Database Write API is not enabled. The response is the same regardless of whether the database exists.  Early access—participating sites only. OAuth scopes alone do not enable access to these Write operations.  App access or authorization policies can also return 403; those platform responses do not guarantee a Databases error envelope.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database is unavailable or the caller lacks view or edit permission. These cases are intentionally indistinguishable. PATCH returns &#x60;ENTRY_NOT_FOUND&#x60; when a target entry does not exist in an accessible database.
     * <p><b>413</b> - Returned with &#x60;REQUEST_TOO_LARGE&#x60; when the request body exceeds 5 MiB (5,242,880 bytes), another write-processing size budget is exceeded, or the prepared response is too large. Reducing the request body or batch size may help.  &#x60;DATABASE_TOO_LARGE&#x60; means the existing database exceeds the stored-snapshot size limit. Splitting the batch does not bypass this limit. Neither error saves changes from the request.
     * <p><b>415</b> - Returned when the request Content-Type is not application/json.
     * <p><b>429</b> - Returned with &#x60;ADMISSION_LIMIT_EXCEEDED&#x60; when too many concurrent entry write requests are in progress. The request is rejected before any changes are saved. Honor &#x60;Retry-After&#x60; when supplied and retry with backoff.  Other services handling the request can also throttle it. Those responses do not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>500</b> - Returned with &#x60;WRITE_FAILED&#x60; when execution fails before saving, or &#x60;RESPONSE_VALIDATION_FAILED&#x60; when the server-generated response fails schema validation before persistence. Neither error saves changes from the request.  &#x60;WRITE_OUTCOME_UNKNOWN&#x60; indicates that persistence cannot be confirmed or a reliable success response cannot be returned. An unknown outcome does not mean the write failed. Retrying POST can create duplicate entries; retrying PATCH can overwrite intervening edits. Reconcile before deciding to retry. Reads may be stale and do not provide immediate proof of failure.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.  If a request times out and you cannot confirm the outcome, check the database before retrying. Retrying POST can create duplicate rows, and retrying PATCH can overwrite newer edits. Reads may be stale, so an immediate GET does not prove that the write failed.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param databaseUpdateEntriesRequest The databaseUpdateEntriesRequest parameter
     * @return DatabaseEntryWriteResponse
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public DatabaseEntryWriteResponse updateDatabaseEntries(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nonnull DatabaseUpdateEntriesRequest databaseUpdateEntriesRequest) throws RestClientResponseException {
        ParameterizedTypeReference<DatabaseEntryWriteResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateDatabaseEntriesRequestCreation(id, databaseUpdateEntriesRequest).body(localVarReturnType);
    }

    /**
     * Update entries for database
     * &gt; **Early access:** Entry writes are available only on enrolled Confluence &gt; sites. Other sites return &#x60;403 FEATURE_NOT_ENABLED&#x60;. OAuth scopes alone &gt; don&#39;t enable access.  Updates entries (rows) in a database. Each entry supplies its ID and values keyed by field ID; use Get fields for database (&#x60;GET /databases/{id}/fields&#x60;) to map field IDs to names and select options. Text, number, checkbox, date, and select fields are writable.  Supplied values replace the corresponding cell values, including the complete selection for select fields. Omitted fields remain unchanged; explicit clears remove values without reapplying defaults. The batch is validated and saved as a single operation; validation failures do not persist partial results. Success returns entry IDs and zero-based request indexes.  These operations don&#39;t deduplicate requests or replay saved responses. Retrying can overwrite intervening edits. After &#x60;WRITE_OUTCOME_UNKNOWN&#x60;, a gateway failure, or a lost response, the write may have saved. Reconcile before deciding to retry.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff. An immediate read cannot prove that a write failed.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view and edit the database and view its corresponding space.
     * <p><b>200</b> - Returned if the database entries are successfully updated.
     * <p><b>400</b> - Returned with &#x60;INVALID_REQUEST&#x60; for a malformed request body or an invalid entry or field UUID, &#x60;INVALID_ENTRY_COUNT&#x60; for an empty batch or more than 100 entries, &#x60;INVALID_FIELD_VALUE&#x60; for an invalid value or a field-type mismatch, &#x60;UNKNOWN_FIELD&#x60; for an unknown field UUID, &#x60;FIELD_NOT_WRITABLE&#x60; for an unsupported field type, or &#x60;DUPLICATE_ENTRY_ID&#x60; for repeated PATCH entry IDs. Unknown object properties and read-only value metadata are rejected. &#x60;If-Match&#x60; and &#x60;If-None-Match&#x60; return &#x60;UNSUPPORTED_PRECONDITION&#x60;.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned with &#x60;FEATURE_NOT_ENABLED&#x60; when an authenticated request to &#x60;POST /databases/{id}/entries&#x60; or &#x60;PATCH /databases/{id}/entries&#x60; is made from a site where the Database Write API is not enabled. The response is the same regardless of whether the database exists.  Early access—participating sites only. OAuth scopes alone do not enable access to these Write operations.  App access or authorization policies can also return 403; those platform responses do not guarantee a Databases error envelope.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database is unavailable or the caller lacks view or edit permission. These cases are intentionally indistinguishable. PATCH returns &#x60;ENTRY_NOT_FOUND&#x60; when a target entry does not exist in an accessible database.
     * <p><b>413</b> - Returned with &#x60;REQUEST_TOO_LARGE&#x60; when the request body exceeds 5 MiB (5,242,880 bytes), another write-processing size budget is exceeded, or the prepared response is too large. Reducing the request body or batch size may help.  &#x60;DATABASE_TOO_LARGE&#x60; means the existing database exceeds the stored-snapshot size limit. Splitting the batch does not bypass this limit. Neither error saves changes from the request.
     * <p><b>415</b> - Returned when the request Content-Type is not application/json.
     * <p><b>429</b> - Returned with &#x60;ADMISSION_LIMIT_EXCEEDED&#x60; when too many concurrent entry write requests are in progress. The request is rejected before any changes are saved. Honor &#x60;Retry-After&#x60; when supplied and retry with backoff.  Other services handling the request can also throttle it. Those responses do not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>500</b> - Returned with &#x60;WRITE_FAILED&#x60; when execution fails before saving, or &#x60;RESPONSE_VALIDATION_FAILED&#x60; when the server-generated response fails schema validation before persistence. Neither error saves changes from the request.  &#x60;WRITE_OUTCOME_UNKNOWN&#x60; indicates that persistence cannot be confirmed or a reliable success response cannot be returned. An unknown outcome does not mean the write failed. Retrying POST can create duplicate entries; retrying PATCH can overwrite intervening edits. Reconcile before deciding to retry. Reads may be stale and do not provide immediate proof of failure.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.  If a request times out and you cannot confirm the outcome, check the database before retrying. Retrying POST can create duplicate rows, and retrying PATCH can overwrite newer edits. Reads may be stale, so an immediate GET does not prove that the write failed.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param databaseUpdateEntriesRequest The databaseUpdateEntriesRequest parameter
     * @return ResponseEntity&lt;DatabaseEntryWriteResponse&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<DatabaseEntryWriteResponse> updateDatabaseEntriesWithHttpInfo(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nonnull DatabaseUpdateEntriesRequest databaseUpdateEntriesRequest) throws RestClientResponseException {
        ParameterizedTypeReference<DatabaseEntryWriteResponse> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateDatabaseEntriesRequestCreation(id, databaseUpdateEntriesRequest).toEntity(localVarReturnType);
    }

    /**
     * Update entries for database
     * &gt; **Early access:** Entry writes are available only on enrolled Confluence &gt; sites. Other sites return &#x60;403 FEATURE_NOT_ENABLED&#x60;. OAuth scopes alone &gt; don&#39;t enable access.  Updates entries (rows) in a database. Each entry supplies its ID and values keyed by field ID; use Get fields for database (&#x60;GET /databases/{id}/fields&#x60;) to map field IDs to names and select options. Text, number, checkbox, date, and select fields are writable.  Supplied values replace the corresponding cell values, including the complete selection for select fields. Omitted fields remain unchanged; explicit clears remove values without reapplying defaults. The batch is validated and saved as a single operation; validation failures do not persist partial results. Success returns entry IDs and zero-based request indexes.  These operations don&#39;t deduplicate requests or replay saved responses. Retrying can overwrite intervening edits. After &#x60;WRITE_OUTCOME_UNKNOWN&#x60;, a gateway failure, or a lost response, the write may have saved. Reconcile before deciding to retry.  &gt; **Consistency:** Responses may not immediately reflect recent changes. Clients requiring read-after-write confirmation should poll with bounded backoff. An immediate read cannot prove that a write failed.  &gt; **Experimental:** This operation is experimental and may change in backwards-incompatible ways without notice.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view and edit the database and view its corresponding space.
     * <p><b>200</b> - Returned if the database entries are successfully updated.
     * <p><b>400</b> - Returned with &#x60;INVALID_REQUEST&#x60; for a malformed request body or an invalid entry or field UUID, &#x60;INVALID_ENTRY_COUNT&#x60; for an empty batch or more than 100 entries, &#x60;INVALID_FIELD_VALUE&#x60; for an invalid value or a field-type mismatch, &#x60;UNKNOWN_FIELD&#x60; for an unknown field UUID, &#x60;FIELD_NOT_WRITABLE&#x60; for an unsupported field type, or &#x60;DUPLICATE_ENTRY_ID&#x60; for repeated PATCH entry IDs. Unknown object properties and read-only value metadata are rejected. &#x60;If-Match&#x60; and &#x60;If-None-Match&#x60; return &#x60;UNSUPPORTED_PRECONDITION&#x60;.
     * <p><b>401</b> - Returned when authentication credentials are missing, invalid, or are not accepted for this operation. Only the HTTP status is part of the Databases contract.
     * <p><b>403</b> - Returned with &#x60;FEATURE_NOT_ENABLED&#x60; when an authenticated request to &#x60;POST /databases/{id}/entries&#x60; or &#x60;PATCH /databases/{id}/entries&#x60; is made from a site where the Database Write API is not enabled. The response is the same regardless of whether the database exists.  Early access—participating sites only. OAuth scopes alone do not enable access to these Write operations.  App access or authorization policies can also return 403; those platform responses do not guarantee a Databases error envelope.
     * <p><b>404</b> - Returned with &#x60;DATABASE_NOT_FOUND&#x60; when the database is unavailable or the caller lacks view or edit permission. These cases are intentionally indistinguishable. PATCH returns &#x60;ENTRY_NOT_FOUND&#x60; when a target entry does not exist in an accessible database.
     * <p><b>413</b> - Returned with &#x60;REQUEST_TOO_LARGE&#x60; when the request body exceeds 5 MiB (5,242,880 bytes), another write-processing size budget is exceeded, or the prepared response is too large. Reducing the request body or batch size may help.  &#x60;DATABASE_TOO_LARGE&#x60; means the existing database exceeds the stored-snapshot size limit. Splitting the batch does not bypass this limit. Neither error saves changes from the request.
     * <p><b>415</b> - Returned when the request Content-Type is not application/json.
     * <p><b>429</b> - Returned with &#x60;ADMISSION_LIMIT_EXCEEDED&#x60; when too many concurrent entry write requests are in progress. The request is rejected before any changes are saved. Honor &#x60;Retry-After&#x60; when supplied and retry with backoff.  Other services handling the request can also throttle it. Those responses do not guarantee a Databases error envelope or application error code. Clients must honor &#x60;Retry-After&#x60; when it is supplied. &#x60;RateLimit-Reason&#x60; is opaque limiter attribution; it and the legacy &#x60;X-RateLimit-Limit&#x60;, &#x60;X-RateLimit-Remaining&#x60;, and &#x60;X-RateLimit-Reset&#x60; headers are conditional.
     * <p><b>500</b> - Returned with &#x60;WRITE_FAILED&#x60; when execution fails before saving, or &#x60;RESPONSE_VALIDATION_FAILED&#x60; when the server-generated response fails schema validation before persistence. Neither error saves changes from the request.  &#x60;WRITE_OUTCOME_UNKNOWN&#x60; indicates that persistence cannot be confirmed or a reliable success response cannot be returned. An unknown outcome does not mean the write failed. Retrying POST can create duplicate entries; retrying PATCH can overwrite intervening edits. Reconcile before deciding to retry. Reads may be stale and do not provide immediate proof of failure.
     * <p><b>502</b> - Returned without a body when a dependent service returns &#x60;401&#x60; or &#x60;403&#x60;; when an upstream &#x60;5xx&#x60; response is unknown, malformed, untrusted, or not allowlisted; or when another dependent-service I/O failure occurs.
     * <p><b>503</b> - Returned with &#x60;SERVICE_DISABLED&#x60; when the requested operation is not currently available, or with &#x60;SERVICE_UNAVAILABLE&#x60; when a service handling the request or a required dependency is temporarily unavailable. Clients may retry &#x60;SERVICE_UNAVAILABLE&#x60;. &#x60;Retry-After&#x60; is conditional and may be omitted; clients must honor it when present.
     * <p><b>504</b> - Returned with &#x60;REQUEST_TIMEOUT&#x60; and a structured error when an allowlisted dependent-service response reports that the request timed out. A connection, socket, or proxy transport timeout is returned without a response body.  If a request times out and you cannot confirm the outcome, check the database before retrying. Retrying POST can create duplicate rows, and retrying PATCH can overwrite newer edits. Reads may be stale, so an immediate GET does not prove that the write failed.
     * @param id The Confluence content ID of the database, represented as an ASCII decimal-digit string.
     * @param databaseUpdateEntriesRequest The databaseUpdateEntriesRequest parameter
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateDatabaseEntriesWithResponseSpec(@jakarta.annotation.Nonnull String id, @jakarta.annotation.Nonnull DatabaseUpdateEntriesRequest databaseUpdateEntriesRequest) throws RestClientResponseException {
        return updateDatabaseEntriesRequestCreation(id, databaseUpdateEntriesRequest);
    }
}
