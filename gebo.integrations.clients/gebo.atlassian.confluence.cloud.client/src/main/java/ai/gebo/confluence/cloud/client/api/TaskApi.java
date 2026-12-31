package ai.gebo.confluence.cloud.client.api;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;

import ai.gebo.confluence.cloud.client.model.MultiEntityResultTask;
import ai.gebo.confluence.cloud.client.model.PrimaryBodyRepresentation;
import ai.gebo.confluence.cloud.client.model.Task;
import ai.gebo.confluence.cloud.client.model.UpdateTaskRequest;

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
public class TaskApi {
    private ApiClient apiClient;

    public TaskApi() {
        this(new ApiClient());
    }

    public TaskApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ApiClient getApiClient() {
        return apiClient;
    }

    public void setApiClient(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * Get task by id
     * Returns a specific task.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the containing page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested task is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested task or the task was not found.
     * @param id The ID of the task to be returned. If you don&#39;t know the task ID, use Get tasks and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @return Task
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getTaskByIdRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling getTaskById", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Task> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/tasks/{id}", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get task by id
     * Returns a specific task.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the containing page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested task is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested task or the task was not found.
     * @param id The ID of the task to be returned. If you don&#39;t know the task ID, use Get tasks and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @return Task
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public Task getTaskById(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat) throws RestClientResponseException {
        ParameterizedTypeReference<Task> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getTaskByIdRequestCreation(id, bodyFormat).body(localVarReturnType);
    }

    /**
     * Get task by id
     * Returns a specific task.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the containing page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested task is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested task or the task was not found.
     * @param id The ID of the task to be returned. If you don&#39;t know the task ID, use Get tasks and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @return ResponseEntity&lt;Task&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Task> getTaskByIdWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat) throws RestClientResponseException {
        ParameterizedTypeReference<Task> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getTaskByIdRequestCreation(id, bodyFormat).toEntity(localVarReturnType);
    }

    /**
     * Get task by id
     * Returns a specific task.   **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to view the containing page or blog post and its corresponding space.
     * <p><b>200</b> - Returned if the requested task is returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if the calling user does not have permission to view the requested task or the task was not found.
     * @param id The ID of the task to be returned. If you don&#39;t know the task ID, use Get tasks and filter the results.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getTaskByIdWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat) throws RestClientResponseException {
        return getTaskByIdRequestCreation(id, bodyFormat);
    }

    /**
     * Get tasks
     * Returns all tasks. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only tasks that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested tasks are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param includeBlankTasks Specifies whether to include blank tasks in the response. Defaults to &#x60;true&#x60;.
     * @param status Filters on the status of the task.
     * @param taskId Filters on task ID. Multiple IDs can be specified.
     * @param spaceId Filters on the space ID of the task. Multiple IDs can be specified.
     * @param pageId Filters on the page ID of the task. Multiple IDs can be specified. Note - page and blog post filters can be used in conjunction.
     * @param blogpostId Filters on the blog post ID of the task. Multiple IDs can be specified. Note - page and blog post filters can be used in conjunction.
     * @param createdBy Filters on the Account ID of the user who created this task. Multiple IDs can be specified.
     * @param assignedTo Filters on the Account ID of the user to whom this task is assigned. Multiple IDs can be specified.
     * @param completedBy Filters on the Account ID of the user who completed this task. Multiple IDs can be specified.
     * @param createdAtFrom Filters on start of date-time range of task based on creation date (inclusive). Input is epoch time in milliseconds.
     * @param createdAtTo Filters on end of date-time range of task based on creation date (inclusive). Input is epoch time in milliseconds.
     * @param dueAtFrom Filters on start of date-time range of task based on due date (inclusive). Input is epoch time in milliseconds.
     * @param dueAtTo Filters on end of date-time range of task based on due date (inclusive). Input is epoch time in milliseconds.
     * @param completedAtFrom Filters on start of date-time range of task based on completion date (inclusive). Input is epoch time in milliseconds.
     * @param completedAtTo Filters on end of date-time range of task based on completion date (inclusive). Input is epoch time in milliseconds.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of tasks per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultTask
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec getTasksRequestCreation(@jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable Boolean includeBlankTasks, @jakarta.annotation.Nullable String status, @jakarta.annotation.Nullable List<Long> taskId, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable List<Long> pageId, @jakarta.annotation.Nullable List<Long> blogpostId, @jakarta.annotation.Nullable List<String> createdBy, @jakarta.annotation.Nullable List<String> assignedTo, @jakarta.annotation.Nullable List<String> completedBy, @jakarta.annotation.Nullable Long createdAtFrom, @jakarta.annotation.Nullable Long createdAtTo, @jakarta.annotation.Nullable Long dueAtFrom, @jakarta.annotation.Nullable Long dueAtTo, @jakarta.annotation.Nullable Long completedAtFrom, @jakarta.annotation.Nullable Long completedAtTo, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "include-blank-tasks", includeBlankTasks));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "status", status));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "task-id", taskId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "space-id", spaceId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "page-id", pageId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "blogpost-id", blogpostId));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "created-by", createdBy));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "assigned-to", assignedTo));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(ApiClient.CollectionFormat.valueOf("multi".toUpperCase(Locale.ROOT)), "completed-by", completedBy));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "created-at-from", createdAtFrom));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "created-at-to", createdAtTo));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "due-at-from", dueAtFrom));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "due-at-to", dueAtTo));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "completed-at-from", completedAtFrom));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "completed-at-to", completedAtTo));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "cursor", cursor));
        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "limit", limit));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<MultiEntityResultTask> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/tasks", HttpMethod.GET, pathParams, localVarQueryParams, null, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Get tasks
     * Returns all tasks. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only tasks that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested tasks are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param includeBlankTasks Specifies whether to include blank tasks in the response. Defaults to &#x60;true&#x60;.
     * @param status Filters on the status of the task.
     * @param taskId Filters on task ID. Multiple IDs can be specified.
     * @param spaceId Filters on the space ID of the task. Multiple IDs can be specified.
     * @param pageId Filters on the page ID of the task. Multiple IDs can be specified. Note - page and blog post filters can be used in conjunction.
     * @param blogpostId Filters on the blog post ID of the task. Multiple IDs can be specified. Note - page and blog post filters can be used in conjunction.
     * @param createdBy Filters on the Account ID of the user who created this task. Multiple IDs can be specified.
     * @param assignedTo Filters on the Account ID of the user to whom this task is assigned. Multiple IDs can be specified.
     * @param completedBy Filters on the Account ID of the user who completed this task. Multiple IDs can be specified.
     * @param createdAtFrom Filters on start of date-time range of task based on creation date (inclusive). Input is epoch time in milliseconds.
     * @param createdAtTo Filters on end of date-time range of task based on creation date (inclusive). Input is epoch time in milliseconds.
     * @param dueAtFrom Filters on start of date-time range of task based on due date (inclusive). Input is epoch time in milliseconds.
     * @param dueAtTo Filters on end of date-time range of task based on due date (inclusive). Input is epoch time in milliseconds.
     * @param completedAtFrom Filters on start of date-time range of task based on completion date (inclusive). Input is epoch time in milliseconds.
     * @param completedAtTo Filters on end of date-time range of task based on completion date (inclusive). Input is epoch time in milliseconds.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of tasks per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return MultiEntityResultTask
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public MultiEntityResultTask getTasks(@jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable Boolean includeBlankTasks, @jakarta.annotation.Nullable String status, @jakarta.annotation.Nullable List<Long> taskId, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable List<Long> pageId, @jakarta.annotation.Nullable List<Long> blogpostId, @jakarta.annotation.Nullable List<String> createdBy, @jakarta.annotation.Nullable List<String> assignedTo, @jakarta.annotation.Nullable List<String> completedBy, @jakarta.annotation.Nullable Long createdAtFrom, @jakarta.annotation.Nullable Long createdAtTo, @jakarta.annotation.Nullable Long dueAtFrom, @jakarta.annotation.Nullable Long dueAtTo, @jakarta.annotation.Nullable Long completedAtFrom, @jakarta.annotation.Nullable Long completedAtTo, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultTask> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getTasksRequestCreation(bodyFormat, includeBlankTasks, status, taskId, spaceId, pageId, blogpostId, createdBy, assignedTo, completedBy, createdAtFrom, createdAtTo, dueAtFrom, dueAtTo, completedAtFrom, completedAtTo, cursor, limit).body(localVarReturnType);
    }

    /**
     * Get tasks
     * Returns all tasks. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only tasks that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested tasks are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param includeBlankTasks Specifies whether to include blank tasks in the response. Defaults to &#x60;true&#x60;.
     * @param status Filters on the status of the task.
     * @param taskId Filters on task ID. Multiple IDs can be specified.
     * @param spaceId Filters on the space ID of the task. Multiple IDs can be specified.
     * @param pageId Filters on the page ID of the task. Multiple IDs can be specified. Note - page and blog post filters can be used in conjunction.
     * @param blogpostId Filters on the blog post ID of the task. Multiple IDs can be specified. Note - page and blog post filters can be used in conjunction.
     * @param createdBy Filters on the Account ID of the user who created this task. Multiple IDs can be specified.
     * @param assignedTo Filters on the Account ID of the user to whom this task is assigned. Multiple IDs can be specified.
     * @param completedBy Filters on the Account ID of the user who completed this task. Multiple IDs can be specified.
     * @param createdAtFrom Filters on start of date-time range of task based on creation date (inclusive). Input is epoch time in milliseconds.
     * @param createdAtTo Filters on end of date-time range of task based on creation date (inclusive). Input is epoch time in milliseconds.
     * @param dueAtFrom Filters on start of date-time range of task based on due date (inclusive). Input is epoch time in milliseconds.
     * @param dueAtTo Filters on end of date-time range of task based on due date (inclusive). Input is epoch time in milliseconds.
     * @param completedAtFrom Filters on start of date-time range of task based on completion date (inclusive). Input is epoch time in milliseconds.
     * @param completedAtTo Filters on end of date-time range of task based on completion date (inclusive). Input is epoch time in milliseconds.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of tasks per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseEntity&lt;MultiEntityResultTask&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<MultiEntityResultTask> getTasksWithHttpInfo(@jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable Boolean includeBlankTasks, @jakarta.annotation.Nullable String status, @jakarta.annotation.Nullable List<Long> taskId, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable List<Long> pageId, @jakarta.annotation.Nullable List<Long> blogpostId, @jakarta.annotation.Nullable List<String> createdBy, @jakarta.annotation.Nullable List<String> assignedTo, @jakarta.annotation.Nullable List<String> completedBy, @jakarta.annotation.Nullable Long createdAtFrom, @jakarta.annotation.Nullable Long createdAtTo, @jakarta.annotation.Nullable Long dueAtFrom, @jakarta.annotation.Nullable Long dueAtTo, @jakarta.annotation.Nullable Long completedAtFrom, @jakarta.annotation.Nullable Long completedAtTo, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        ParameterizedTypeReference<MultiEntityResultTask> localVarReturnType = new ParameterizedTypeReference<>() {};
        return getTasksRequestCreation(bodyFormat, includeBlankTasks, status, taskId, spaceId, pageId, blogpostId, createdBy, assignedTo, completedBy, createdAtFrom, createdAtTo, dueAtFrom, dueAtTo, completedAtFrom, completedAtTo, cursor, limit).toEntity(localVarReturnType);
    }

    /**
     * Get tasks
     * Returns all tasks. The number of results is limited by the &#x60;limit&#x60; parameter and additional results (if available) will be available through the &#x60;next&#x60; URL present in the &#x60;Link&#x60; response header.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to access the Confluence site (&#39;Can use&#39; global permission). Only tasks that the user has permission to view will be returned.
     * <p><b>200</b> - Returned if the requested tasks are returned.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @param includeBlankTasks Specifies whether to include blank tasks in the response. Defaults to &#x60;true&#x60;.
     * @param status Filters on the status of the task.
     * @param taskId Filters on task ID. Multiple IDs can be specified.
     * @param spaceId Filters on the space ID of the task. Multiple IDs can be specified.
     * @param pageId Filters on the page ID of the task. Multiple IDs can be specified. Note - page and blog post filters can be used in conjunction.
     * @param blogpostId Filters on the blog post ID of the task. Multiple IDs can be specified. Note - page and blog post filters can be used in conjunction.
     * @param createdBy Filters on the Account ID of the user who created this task. Multiple IDs can be specified.
     * @param assignedTo Filters on the Account ID of the user to whom this task is assigned. Multiple IDs can be specified.
     * @param completedBy Filters on the Account ID of the user who completed this task. Multiple IDs can be specified.
     * @param createdAtFrom Filters on start of date-time range of task based on creation date (inclusive). Input is epoch time in milliseconds.
     * @param createdAtTo Filters on end of date-time range of task based on creation date (inclusive). Input is epoch time in milliseconds.
     * @param dueAtFrom Filters on start of date-time range of task based on due date (inclusive). Input is epoch time in milliseconds.
     * @param dueAtTo Filters on end of date-time range of task based on due date (inclusive). Input is epoch time in milliseconds.
     * @param completedAtFrom Filters on start of date-time range of task based on completion date (inclusive). Input is epoch time in milliseconds.
     * @param completedAtTo Filters on end of date-time range of task based on completion date (inclusive). Input is epoch time in milliseconds.
     * @param cursor Used for pagination, this opaque cursor will be returned in the &#x60;next&#x60; URL in the &#x60;Link&#x60; response header. Use the relative URL in the &#x60;Link&#x60; header to retrieve the &#x60;next&#x60; set of results.
     * @param limit Maximum number of tasks per result to return. If more results exist, use the &#x60;Link&#x60; header to retrieve a relative URL that will return the next set of results.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec getTasksWithResponseSpec(@jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat, @jakarta.annotation.Nullable Boolean includeBlankTasks, @jakarta.annotation.Nullable String status, @jakarta.annotation.Nullable List<Long> taskId, @jakarta.annotation.Nullable List<Long> spaceId, @jakarta.annotation.Nullable List<Long> pageId, @jakarta.annotation.Nullable List<Long> blogpostId, @jakarta.annotation.Nullable List<String> createdBy, @jakarta.annotation.Nullable List<String> assignedTo, @jakarta.annotation.Nullable List<String> completedBy, @jakarta.annotation.Nullable Long createdAtFrom, @jakarta.annotation.Nullable Long createdAtTo, @jakarta.annotation.Nullable Long dueAtFrom, @jakarta.annotation.Nullable Long dueAtTo, @jakarta.annotation.Nullable Long completedAtFrom, @jakarta.annotation.Nullable Long completedAtTo, @jakarta.annotation.Nullable String cursor, @jakarta.annotation.Nullable Integer limit) throws RestClientResponseException {
        return getTasksRequestCreation(bodyFormat, includeBlankTasks, status, taskId, spaceId, pageId, blogpostId, createdBy, assignedTo, completedBy, createdAtFrom, createdAtTo, dueAtFrom, dueAtTo, completedAtFrom, completedAtTo, cursor, limit);
    }

    /**
     * Update task
     * Update a task by id. This endpoint currently only supports updating task status.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the containing page or blog post and view its corresponding space.
     * <p><b>200</b> - Returned if the requested task is updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided task does not exist - The user does not have permissions to view the task - The user does not have the needed permissions to update the containing page or blog post in the corresponding space
     * @param id The ID of the task to be updated. If you don&#39;t know the task ID, use Get tasks and filter the results.
     * @param updateTaskRequest The updateTaskRequest parameter
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @return Task
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    private ResponseSpec updateTaskRequestCreation(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdateTaskRequest updateTaskRequest, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat) throws RestClientResponseException {
        // verify the required parameter 'id' is set
        if (id == null) {
            throw new RestClientResponseException("Missing the required parameter 'id' when calling updateTask", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // verify the required parameter 'updateTaskRequest' is set
        if (updateTaskRequest == null) {
            throw new RestClientResponseException("Missing the required parameter 'updateTaskRequest' when calling updateTask", HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), null, null, null);
        }
        // create path and map variables
        final Map<String, Object> pathParams = new HashMap<>();

        pathParams.put("id", id);

        final MultiValueMap<String, String> localVarQueryParams = new LinkedMultiValueMap<>();
        final HttpHeaders headerParams = new HttpHeaders();
        final MultiValueMap<String, String> cookieParams = new LinkedMultiValueMap<>();
        final MultiValueMap<String, Object> formParams = new LinkedMultiValueMap<>();

        localVarQueryParams.putAll(apiClient.parameterToMultiValueMap(null, "body-format", bodyFormat));

        final String[] localVarAccepts = { 
            "application/json"
        };
        final List<MediaType> localVarAccept = apiClient.selectHeaderAccept(localVarAccepts);
        final String[] localVarContentTypes = { 
            "application/json"
        };
        final MediaType localVarContentType = apiClient.selectHeaderContentType(localVarContentTypes);

        String[] localVarAuthNames = new String[] { "basicAuth", "oAuthDefinitions" };

        ParameterizedTypeReference<Task> localVarReturnType = new ParameterizedTypeReference<>() {};
        return apiClient.invokeAPI("/tasks/{id}", HttpMethod.PUT, pathParams, localVarQueryParams, updateTaskRequest, headerParams, cookieParams, formParams, localVarAccept, localVarContentType, localVarAuthNames, localVarReturnType);
    }

    /**
     * Update task
     * Update a task by id. This endpoint currently only supports updating task status.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the containing page or blog post and view its corresponding space.
     * <p><b>200</b> - Returned if the requested task is updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided task does not exist - The user does not have permissions to view the task - The user does not have the needed permissions to update the containing page or blog post in the corresponding space
     * @param id The ID of the task to be updated. If you don&#39;t know the task ID, use Get tasks and filter the results.
     * @param updateTaskRequest The updateTaskRequest parameter
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @return Task
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public Task updateTask(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdateTaskRequest updateTaskRequest, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat) throws RestClientResponseException {
        ParameterizedTypeReference<Task> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateTaskRequestCreation(id, updateTaskRequest, bodyFormat).body(localVarReturnType);
    }

    /**
     * Update task
     * Update a task by id. This endpoint currently only supports updating task status.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the containing page or blog post and view its corresponding space.
     * <p><b>200</b> - Returned if the requested task is updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided task does not exist - The user does not have permissions to view the task - The user does not have the needed permissions to update the containing page or blog post in the corresponding space
     * @param id The ID of the task to be updated. If you don&#39;t know the task ID, use Get tasks and filter the results.
     * @param updateTaskRequest The updateTaskRequest parameter
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @return ResponseEntity&lt;Task&gt;
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseEntity<Task> updateTaskWithHttpInfo(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdateTaskRequest updateTaskRequest, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat) throws RestClientResponseException {
        ParameterizedTypeReference<Task> localVarReturnType = new ParameterizedTypeReference<>() {};
        return updateTaskRequestCreation(id, updateTaskRequest, bodyFormat).toEntity(localVarReturnType);
    }

    /**
     * Update task
     * Update a task by id. This endpoint currently only supports updating task status.  **[Permissions](https://confluence.atlassian.com/x/_AozKw) required**: Permission to edit the containing page or blog post and view its corresponding space.
     * <p><b>200</b> - Returned if the requested task is updated.
     * <p><b>400</b> - Returned if an invalid request is provided.
     * <p><b>401</b> - Returned if the authentication credentials are incorrect or missing from the request.
     * <p><b>404</b> - Returned if: - The provided task does not exist - The user does not have permissions to view the task - The user does not have the needed permissions to update the containing page or blog post in the corresponding space
     * @param id The ID of the task to be updated. If you don&#39;t know the task ID, use Get tasks and filter the results.
     * @param updateTaskRequest The updateTaskRequest parameter
     * @param bodyFormat The content format types to be returned in the &#x60;body&#x60; field of the response. If available, the representation will be available under a response field of the same name under the &#x60;body&#x60; field.
     * @return ResponseSpec
     * @throws RestClientResponseException if an error occurs while attempting to invoke the API
     */
    public ResponseSpec updateTaskWithResponseSpec(@jakarta.annotation.Nonnull Long id, @jakarta.annotation.Nonnull UpdateTaskRequest updateTaskRequest, @jakarta.annotation.Nullable PrimaryBodyRepresentation bodyFormat) throws RestClientResponseException {
        return updateTaskRequestCreation(id, updateTaskRequest, bodyFormat);
    }
}
