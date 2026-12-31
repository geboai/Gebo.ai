# GeboAiClient.ContentsAclUpdateControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**getContentsAclUpdateStatus**](ContentsAclUpdateControllerApi.md#getContentsAclUpdateStatus) | **POST** /api/admin/ContentsAclUpdateController/getContentsAclUpdateStatus | 
[**startContentsAclUpdate**](ContentsAclUpdateControllerApi.md#startContentsAclUpdate) | **POST** /api/admin/ContentsAclUpdateController/startContentsAclUpdate | 
[**stopContentsAclUpdate**](ContentsAclUpdateControllerApi.md#stopContentsAclUpdate) | **POST** /api/admin/ContentsAclUpdateController/stopContentsAclUpdate | 
[**streamContentsAclUpdateProgress**](ContentsAclUpdateControllerApi.md#streamContentsAclUpdateProgress) | **POST** /api/admin/ContentsAclUpdateController/streamContentsAclUpdateProgress | 

<a name="getContentsAclUpdateStatus"></a>
# **getContentsAclUpdateStatus**
> ContentsAclUpdateStatus getContentsAclUpdateStatus(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ContentsAclUpdateControllerApi();
let body = new GeboAiClient.GObjectRefGBaseObject(); // GObjectRefGBaseObject | 

apiInstance.getContentsAclUpdateStatus(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GObjectRefGBaseObject**](GObjectRefGBaseObject.md)|  | 

### Return type

[**ContentsAclUpdateStatus**](ContentsAclUpdateStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="startContentsAclUpdate"></a>
# **startContentsAclUpdate**
> OperationStatusContentsAclUpdateProgress startContentsAclUpdate(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ContentsAclUpdateControllerApi();
let body = new GeboAiClient.GObjectRefGBaseObject(); // GObjectRefGBaseObject | 

apiInstance.startContentsAclUpdate(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GObjectRefGBaseObject**](GObjectRefGBaseObject.md)|  | 

### Return type

[**OperationStatusContentsAclUpdateProgress**](OperationStatusContentsAclUpdateProgress.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="stopContentsAclUpdate"></a>
# **stopContentsAclUpdate**
> ContentsAclUpdateProgress stopContentsAclUpdate(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ContentsAclUpdateControllerApi();
let body = new GeboAiClient.ContentsAclUpdateJobParam(); // ContentsAclUpdateJobParam | 

apiInstance.stopContentsAclUpdate(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ContentsAclUpdateJobParam**](ContentsAclUpdateJobParam.md)|  | 

### Return type

[**ContentsAclUpdateProgress**](ContentsAclUpdateProgress.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="streamContentsAclUpdateProgress"></a>
# **streamContentsAclUpdateProgress**
> [ServerSentEventContentsAclUpdateProgress] streamContentsAclUpdateProgress(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ContentsAclUpdateControllerApi();
let body = new GeboAiClient.ContentsAclUpdateJobParam(); // ContentsAclUpdateJobParam | 

apiInstance.streamContentsAclUpdateProgress(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ContentsAclUpdateJobParam**](ContentsAclUpdateJobParam.md)|  | 

### Return type

[**[ServerSentEventContentsAclUpdateProgress]**](ServerSentEventContentsAclUpdateProgress.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: text/event-stream

