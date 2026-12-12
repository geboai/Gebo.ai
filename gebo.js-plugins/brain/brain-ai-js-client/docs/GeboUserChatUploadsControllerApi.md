# BrainClient.GeboUserChatUploadsControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**acceptedFileTypes**](GeboUserChatUploadsControllerApi.md#acceptedFileTypes) | **GET** /api/users/GeboUserChatUploadsController/acceptedFileTypes | 
[**chatSessionCreateWithUpload**](GeboUserChatUploadsControllerApi.md#chatSessionCreateWithUpload) | **POST** /api/users/GeboUserChatUploadsController/chatSessionCreateWithUpload/{chatModelCode} | 
[**chatSessionUpload**](GeboUserChatUploadsControllerApi.md#chatSessionUpload) | **POST** /api/users/GeboUserChatUploadsController/chatSessionUpload/{userSessionCode} | 
[**deleteSessionUploads**](GeboUserChatUploadsControllerApi.md#deleteSessionUploads) | **DELETE** /api/users/GeboUserChatUploadsController/deleteSessionUploads/{userSessionCode} | 
[**ragChatSessionCreateWithUpload**](GeboUserChatUploadsControllerApi.md#ragChatSessionCreateWithUpload) | **POST** /api/users/GeboUserChatUploadsController/ragChatSessionCreateWithUpload/{chatProfileCode} | 
[**serveContent**](GeboUserChatUploadsControllerApi.md#serveContent) | **GET** /api/users/GeboUserChatUploadsController/serveContent/{userSessionCode}/{uploadedContentId} | 

<a name="acceptedFileTypes"></a>
# **acceptedFileTypes**
> GChatUploadFileTypes acceptedFileTypes(opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboUserChatUploadsControllerApi();
let opts = { 
  'userSessionCode': "userSessionCode_example", // String | 
  'chatProfileCode': "chatProfileCode_example" // String | 
};
apiInstance.acceptedFileTypes(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **userSessionCode** | **String**|  | [optional] 
 **chatProfileCode** | **String**|  | [optional] 

### Return type

[**GChatUploadFileTypes**](GChatUploadFileTypes.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="chatSessionCreateWithUpload"></a>
# **chatSessionCreateWithUpload**
> OperationStatusUploadsWithNewChat chatSessionCreateWithUpload(chatModelCode, opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboUserChatUploadsControllerApi();
let chatModelCode = "chatModelCode_example"; // String | 
let opts = { 
  'files': ["QmFzZTY0IGV4YW1wbGU="] // [Blob] | 
};
apiInstance.chatSessionCreateWithUpload(chatModelCode, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **chatModelCode** | **String**|  | 
 **files** | [**[Blob]**](Blob.md)|  | [optional] 

### Return type

[**OperationStatusUploadsWithNewChat**](OperationStatusUploadsWithNewChat.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: multipart/form-data
 - **Accept**: application/json

<a name="chatSessionUpload"></a>
# **chatSessionUpload**
> OperationStatusListUserUploadedContent chatSessionUpload(userSessionCode, opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboUserChatUploadsControllerApi();
let userSessionCode = "userSessionCode_example"; // String | 
let opts = { 
  'files': ["QmFzZTY0IGV4YW1wbGU="] // [Blob] | 
};
apiInstance.chatSessionUpload(userSessionCode, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **userSessionCode** | **String**|  | 
 **files** | [**[Blob]**](Blob.md)|  | [optional] 

### Return type

[**OperationStatusListUserUploadedContent**](OperationStatusListUserUploadedContent.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: multipart/form-data
 - **Accept**: application/json

<a name="deleteSessionUploads"></a>
# **deleteSessionUploads**
> OperationStatusListUserUploadedContent deleteSessionUploads(body, userSessionCode)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboUserChatUploadsControllerApi();
let body = [new BrainClient.UserUploadedContent()]; // [UserUploadedContent] | 
let userSessionCode = "userSessionCode_example"; // String | 

apiInstance.deleteSessionUploads(body, userSessionCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**[UserUploadedContent]**](UserUploadedContent.md)|  | 
 **userSessionCode** | **String**|  | 

### Return type

[**OperationStatusListUserUploadedContent**](OperationStatusListUserUploadedContent.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="ragChatSessionCreateWithUpload"></a>
# **ragChatSessionCreateWithUpload**
> OperationStatusUploadsWithNewChat ragChatSessionCreateWithUpload(chatProfileCode, opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboUserChatUploadsControllerApi();
let chatProfileCode = "chatProfileCode_example"; // String | 
let opts = { 
  'files': ["QmFzZTY0IGV4YW1wbGU="] // [Blob] | 
};
apiInstance.ragChatSessionCreateWithUpload(chatProfileCode, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **chatProfileCode** | **String**|  | 
 **files** | [**[Blob]**](Blob.md)|  | [optional] 

### Return type

[**OperationStatusUploadsWithNewChat**](OperationStatusUploadsWithNewChat.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: multipart/form-data
 - **Accept**: application/json

<a name="serveContent"></a>
# **serveContent**
> serveContent(userSessionCode, uploadedContentId)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboUserChatUploadsControllerApi();
let userSessionCode = "userSessionCode_example"; // String | 
let uploadedContentId = "uploadedContentId_example"; // String | 

apiInstance.serveContent(userSessionCode, uploadedContentId).then(() => {
  console.log('API called successfully.');
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **userSessionCode** | **String**|  | 
 **uploadedContentId** | **String**|  | 

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: Not defined

