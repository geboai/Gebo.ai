# BrainClient.GeboChatLibrariesControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**downloadChatLibraryResource**](GeboChatLibrariesControllerApi.md#downloadChatLibraryResource) | **GET** /api/users/GeboChatLibrariesController/downloadChatLibraryResource | 
[**getChatLibraryInstance**](GeboChatLibrariesControllerApi.md#getChatLibraryInstance) | **GET** /api/users/GeboChatLibrariesController/getChatLibraryInstance | 
[**getChatWrittenFiles**](GeboChatLibrariesControllerApi.md#getChatWrittenFiles) | **GET** /api/users/GeboChatLibrariesController/getChatWrittenFiles | 

<a name="downloadChatLibraryResource"></a>
# **downloadChatLibraryResource**
> downloadChatLibraryResource(chatCode, libraryTypeId, resourceId)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatLibrariesControllerApi();
let chatCode = "chatCode_example"; // String | 
let libraryTypeId = "libraryTypeId_example"; // String | 
let resourceId = "resourceId_example"; // String | 

apiInstance.downloadChatLibraryResource(chatCode, libraryTypeId, resourceId).then(() => {
  console.log('API called successfully.');
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **chatCode** | **String**|  | 
 **libraryTypeId** | **String**|  | 
 **resourceId** | **String**|  | 

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: Not defined

<a name="getChatLibraryInstance"></a>
# **getChatLibraryInstance**
> [AIToolsAndResourcesLibraryInstance] getChatLibraryInstance(chatCode)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatLibrariesControllerApi();
let chatCode = "chatCode_example"; // String | 

apiInstance.getChatLibraryInstance(chatCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **chatCode** | **String**|  | 

### Return type

[**[AIToolsAndResourcesLibraryInstance]**](AIToolsAndResourcesLibraryInstance.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getChatWrittenFiles"></a>
# **getChatWrittenFiles**
> [ChatWrittenFile] getChatWrittenFiles(chatCode)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatLibrariesControllerApi();
let chatCode = "chatCode_example"; // String | 

apiInstance.getChatWrittenFiles(chatCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **chatCode** | **String**|  | 

### Return type

[**[ChatWrittenFile]**](ChatWrittenFile.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

