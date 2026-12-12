# GeboAiClient.SessionsAdminControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**getActiveSessionsCount**](SessionsAdminControllerApi.md#getActiveSessionsCount) | **GET** /api/admin/SessionsAdminController/getActiveSessionsCount | 
[**getSessionsPagedList**](SessionsAdminControllerApi.md#getSessionsPagedList) | **POST** /api/admin/SessionsAdminController/getSessionsPagedList | 
[**revokeSession**](SessionsAdminControllerApi.md#revokeSession) | **POST** /api/admin/SessionsAdminController/revokeSession | 
[**revokeUserSessions**](SessionsAdminControllerApi.md#revokeUserSessions) | **POST** /api/admin/SessionsAdminController/revokeUserSessions | 

<a name="getActiveSessionsCount"></a>
# **getActiveSessionsCount**
> &#x27;Number&#x27; getActiveSessionsCount(opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SessionsAdminControllerApi();
let opts = { 
  'withinMinutes': 15 // Number | 
};
apiInstance.getActiveSessionsCount(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **withinMinutes** | **Number**|  | [optional] [default to 15]

### Return type

**&#x27;Number&#x27;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getSessionsPagedList"></a>
# **getSessionsPagedList**
> PagedModelGUserSession getSessionsPagedList(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SessionsAdminControllerApi();
let body = new GeboAiClient.SessionsPageRequest(); // SessionsPageRequest | 

apiInstance.getSessionsPagedList(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**SessionsPageRequest**](SessionsPageRequest.md)|  | 

### Return type

[**PagedModelGUserSession**](PagedModelGUserSession.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="revokeSession"></a>
# **revokeSession**
> GUserSession revokeSession(code)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SessionsAdminControllerApi();
let code = "code_example"; // String | 

apiInstance.revokeSession(code).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **code** | **String**|  | 

### Return type

[**GUserSession**](GUserSession.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="revokeUserSessions"></a>
# **revokeUserSessions**
> &#x27;Number&#x27; revokeUserSessions(username)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SessionsAdminControllerApi();
let username = "username_example"; // String | 

apiInstance.revokeUserSessions(username).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **username** | **String**|  | 

### Return type

**&#x27;Number&#x27;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

