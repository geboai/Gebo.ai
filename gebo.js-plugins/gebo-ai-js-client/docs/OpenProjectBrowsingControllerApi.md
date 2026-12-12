# GeboAiClient.OpenProjectBrowsingControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**browseOpenProjectPath**](OpenProjectBrowsingControllerApi.md#browseOpenProjectPath) | **POST** /api/admin/OpenProjectBrowsingController/browseOpenProjectPath | 
[**getOpenProjectNavigationStatus**](OpenProjectBrowsingControllerApi.md#getOpenProjectNavigationStatus) | **POST** /api/admin/OpenProjectBrowsingController/getOpenProjectNavigationStatus | 
[**getOpenProjectRoots**](OpenProjectBrowsingControllerApi.md#getOpenProjectRoots) | **GET** /api/admin/OpenProjectBrowsingController/getOpenProjectRoots | 

<a name="browseOpenProjectPath"></a>
# **browseOpenProjectPath**
> OperationStatusListPathInfo browseOpenProjectPath(body, systemCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectBrowsingControllerApi();
let body = new GeboAiClient.BrowseParam(); // BrowseParam | 
let systemCode = "systemCode_example"; // String | 

apiInstance.browseOpenProjectPath(body, systemCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**BrowseParam**](BrowseParam.md)|  | 
 **systemCode** | **String**|  | 

### Return type

[**OperationStatusListPathInfo**](OperationStatusListPathInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="getOpenProjectNavigationStatus"></a>
# **getOpenProjectNavigationStatus**
> OperationStatusListVirtualFilesystemNavigationTreeStatus getOpenProjectNavigationStatus(body, systemCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectBrowsingControllerApi();
let body = [new GeboAiClient.VFilesystemReference()]; // [VFilesystemReference] | 
let systemCode = "systemCode_example"; // String | 

apiInstance.getOpenProjectNavigationStatus(body, systemCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**[VFilesystemReference]**](VFilesystemReference.md)|  | 
 **systemCode** | **String**|  | 

### Return type

[**OperationStatusListVirtualFilesystemNavigationTreeStatus**](OperationStatusListVirtualFilesystemNavigationTreeStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="getOpenProjectRoots"></a>
# **getOpenProjectRoots**
> OperationStatusListGVirtualFilesystemRoot getOpenProjectRoots(systemCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectBrowsingControllerApi();
let systemCode = "systemCode_example"; // String | 

apiInstance.getOpenProjectRoots(systemCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **systemCode** | **String**|  | 

### Return type

[**OperationStatusListGVirtualFilesystemRoot**](OperationStatusListGVirtualFilesystemRoot.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

