# GeboAiClient.FileUploadsControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**createUploadsFolder**](FileUploadsControllerApi.md#createUploadsFolder) | **POST** /api/admin/FileUploadsController/createUploadsFolder | 
[**deleteUploadedFiles**](FileUploadsControllerApi.md#deleteUploadedFiles) | **POST** /api/admin/FileUploadsController/deleteUploadedFiles | 
[**deleteUploadsEndpoint**](FileUploadsControllerApi.md#deleteUploadsEndpoint) | **POST** /api/admin/FileUploadsController/deleteUploadsEndpoint | 
[**findUploadsEndpointsByProject**](FileUploadsControllerApi.md#findUploadsEndpointsByProject) | **GET** /api/admin/FileUploadsController/findUploadsEndpointsByProject | 
[**findUploadsEndpointsByQbe**](FileUploadsControllerApi.md#findUploadsEndpointsByQbe) | **POST** /api/admin/FileUploadsController/findUploadsEndpointsByQbe | 
[**getUploadableFilesExtensions**](FileUploadsControllerApi.md#getUploadableFilesExtensions) | **GET** /api/admin/FileUploadsController/getUploadableFilesExtensions | 
[**getUploadsSystemTypes**](FileUploadsControllerApi.md#getUploadsSystemTypes) | **GET** /api/admin/FileUploadsController/getFileSystemSystemTypes | 
[**getUploadsSystems**](FileUploadsControllerApi.md#getUploadsSystems) | **GET** /api/admin/FileUploadsController/getUploadsSystems | 
[**insertUploadsEndpoint**](FileUploadsControllerApi.md#insertUploadsEndpoint) | **POST** /api/admin/FileUploadsController/insertUploadsEndpoint | 
[**listUploadedFiles**](FileUploadsControllerApi.md#listUploadedFiles) | **GET** /api/admin/FileUploadsController/listUploadedFiles | 
[**listUploadedFilesTree**](FileUploadsControllerApi.md#listUploadedFilesTree) | **GET** /api/admin/FileUploadsController/listUploadedFilesTree | 
[**publishUploadsEndpoint**](FileUploadsControllerApi.md#publishUploadsEndpoint) | **POST** /api/admin/FileUploadsController/publishUploadsEndpoint | 
[**updateUploadsEndpoint**](FileUploadsControllerApi.md#updateUploadsEndpoint) | **POST** /api/admin/FileUploadsController/updateUploadsEndpoint | 

<a name="createUploadsFolder"></a>
# **createUploadsFolder**
> OperationStatusUploadedFileNode createUploadsFolder(endpointCode, folderPath)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.FileUploadsControllerApi();
let endpointCode = "endpointCode_example"; // String | 
let folderPath = "folderPath_example"; // String | 

apiInstance.createUploadsFolder(endpointCode, folderPath).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **endpointCode** | **String**|  | 
 **folderPath** | **String**|  | 

### Return type

[**OperationStatusUploadedFileNode**](OperationStatusUploadedFileNode.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="deleteUploadedFiles"></a>
# **deleteUploadedFiles**
> OperationStatusGUploadsProjectEndpoint deleteUploadedFiles(body, endpointCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.FileUploadsControllerApi();
let body = ["body_example"]; // [String] | 
let endpointCode = "endpointCode_example"; // String | 

apiInstance.deleteUploadedFiles(body, endpointCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**[String]**](String.md)|  | 
 **endpointCode** | **String**|  | 

### Return type

[**OperationStatusGUploadsProjectEndpoint**](OperationStatusGUploadsProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="deleteUploadsEndpoint"></a>
# **deleteUploadsEndpoint**
> deleteUploadsEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.FileUploadsControllerApi();
let body = new GeboAiClient.GUploadsProjectEndpoint(); // GUploadsProjectEndpoint | 

apiInstance.deleteUploadsEndpoint(body).then(() => {
  console.log('API called successfully.');
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GUploadsProjectEndpoint**](GUploadsProjectEndpoint.md)|  | 

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: Not defined

<a name="findUploadsEndpointsByProject"></a>
# **findUploadsEndpointsByProject**
> [GUploadsProjectEndpoint] findUploadsEndpointsByProject(parentProjectCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.FileUploadsControllerApi();
let parentProjectCode = "parentProjectCode_example"; // String | 

apiInstance.findUploadsEndpointsByProject(parentProjectCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **parentProjectCode** | **String**|  | 

### Return type

[**[GUploadsProjectEndpoint]**](GUploadsProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findUploadsEndpointsByQbe"></a>
# **findUploadsEndpointsByQbe**
> [GUploadsProjectEndpoint] findUploadsEndpointsByQbe(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.FileUploadsControllerApi();
let body = new GeboAiClient.GUploadsProjectEndpoint(); // GUploadsProjectEndpoint | 

apiInstance.findUploadsEndpointsByQbe(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GUploadsProjectEndpoint**](GUploadsProjectEndpoint.md)|  | 

### Return type

[**[GUploadsProjectEndpoint]**](GUploadsProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="getUploadableFilesExtensions"></a>
# **getUploadableFilesExtensions**
> [&#x27;String&#x27;] getUploadableFilesExtensions()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.FileUploadsControllerApi();
apiInstance.getUploadableFilesExtensions().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

**[&#x27;String&#x27;]**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getUploadsSystemTypes"></a>
# **getUploadsSystemTypes**
> [GContentManagementSystemType] getUploadsSystemTypes()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.FileUploadsControllerApi();
apiInstance.getUploadsSystemTypes().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GContentManagementSystemType]**](GContentManagementSystemType.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getUploadsSystems"></a>
# **getUploadsSystems**
> [GUploadsContentManagementSystem] getUploadsSystems(opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.FileUploadsControllerApi();
let opts = { 
  'handlerCode': "handlerCode_example" // String | 
};
apiInstance.getUploadsSystems(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **handlerCode** | **String**|  | [optional] 

### Return type

[**[GUploadsContentManagementSystem]**](GUploadsContentManagementSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: */*

<a name="insertUploadsEndpoint"></a>
# **insertUploadsEndpoint**
> GUploadsProjectEndpoint insertUploadsEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.FileUploadsControllerApi();
let body = new GeboAiClient.GUploadsProjectEndpoint(); // GUploadsProjectEndpoint | 

apiInstance.insertUploadsEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GUploadsProjectEndpoint**](GUploadsProjectEndpoint.md)|  | 

### Return type

[**GUploadsProjectEndpoint**](GUploadsProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="listUploadedFiles"></a>
# **listUploadedFiles**
> [UploadedFileInfo] listUploadedFiles(endpointCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.FileUploadsControllerApi();
let endpointCode = "endpointCode_example"; // String | 

apiInstance.listUploadedFiles(endpointCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **endpointCode** | **String**|  | 

### Return type

[**[UploadedFileInfo]**](UploadedFileInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="listUploadedFilesTree"></a>
# **listUploadedFilesTree**
> UploadedFileNode listUploadedFilesTree(endpointCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.FileUploadsControllerApi();
let endpointCode = "endpointCode_example"; // String | 

apiInstance.listUploadedFilesTree(endpointCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **endpointCode** | **String**|  | 

### Return type

[**UploadedFileNode**](UploadedFileNode.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="publishUploadsEndpoint"></a>
# **publishUploadsEndpoint**
> OperationStatusGJobStatus publishUploadsEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.FileUploadsControllerApi();
let body = new GeboAiClient.GUploadsProjectEndpoint(); // GUploadsProjectEndpoint | 

apiInstance.publishUploadsEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GUploadsProjectEndpoint**](GUploadsProjectEndpoint.md)|  | 

### Return type

[**OperationStatusGJobStatus**](OperationStatusGJobStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateUploadsEndpoint"></a>
# **updateUploadsEndpoint**
> GUploadsProjectEndpoint updateUploadsEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.FileUploadsControllerApi();
let body = new GeboAiClient.GUploadsProjectEndpoint(); // GUploadsProjectEndpoint | 

apiInstance.updateUploadsEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GUploadsProjectEndpoint**](GUploadsProjectEndpoint.md)|  | 

### Return type

[**GUploadsProjectEndpoint**](GUploadsProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

