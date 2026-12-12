# BrainClient.JinferModelsHubControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**describeJinferModel**](JinferModelsHubControllerApi.md#describeJinferModel) | **GET** /api/admin/JinferModelsHubController/describeJinferModel | 
[**describeJinferModelCompanions**](JinferModelsHubControllerApi.md#describeJinferModelCompanions) | **POST** /api/admin/JinferModelsHubController/describeJinferModelCompanions | 
[**getJinferCachedModels**](JinferModelsHubControllerApi.md#getJinferCachedModels) | **GET** /api/admin/JinferModelsHubController/getJinferCachedModels | 
[**getJinferCatalogModels**](JinferModelsHubControllerApi.md#getJinferCatalogModels) | **GET** /api/admin/JinferModelsHubController/getJinferCatalogModels | 
[**getJinferDownloadStatus**](JinferModelsHubControllerApi.md#getJinferDownloadStatus) | **GET** /api/admin/JinferModelsHubController/getJinferDownloadStatus | 
[**getJinferDownloads**](JinferModelsHubControllerApi.md#getJinferDownloads) | **GET** /api/admin/JinferModelsHubController/getJinferDownloads | 
[**getJinferRepositoryFiles**](JinferModelsHubControllerApi.md#getJinferRepositoryFiles) | **GET** /api/admin/JinferModelsHubController/getJinferRepositoryFiles | 
[**getJinferRuntimeInfo**](JinferModelsHubControllerApi.md#getJinferRuntimeInfo) | **GET** /api/admin/JinferModelsHubController/getJinferRuntimeInfo | 
[**removeJinferCachedModel**](JinferModelsHubControllerApi.md#removeJinferCachedModel) | **POST** /api/admin/JinferModelsHubController/removeJinferCachedModel | 
[**searchJinferHubModels**](JinferModelsHubControllerApi.md#searchJinferHubModels) | **GET** /api/admin/JinferModelsHubController/searchJinferHubModels | 
[**startJinferDownload**](JinferModelsHubControllerApi.md#startJinferDownload) | **POST** /api/admin/JinferModelsHubController/startJinferDownload | 

<a name="describeJinferModel"></a>
# **describeJinferModel**
> OperationStatusJinferRemoteModelInfo describeJinferModel(kind, ref, opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferModelsHubControllerApi();
let kind = "kind_example"; // String | 
let ref = "ref_example"; // String | 
let opts = { 
  'secretCode': "secretCode_example" // String | 
};
apiInstance.describeJinferModel(kind, ref, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **kind** | **String**|  | 
 **ref** | **String**|  | 
 **secretCode** | **String**|  | [optional] 

### Return type

[**OperationStatusJinferRemoteModelInfo**](OperationStatusJinferRemoteModelInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="describeJinferModelCompanions"></a>
# **describeJinferModelCompanions**
> OperationStatusListJinferModelCompanion describeJinferModelCompanions(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferModelsHubControllerApi();
let body = new BrainClient.JinferDownloadRequest(); // JinferDownloadRequest | 

apiInstance.describeJinferModelCompanions(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**JinferDownloadRequest**](JinferDownloadRequest.md)|  | 

### Return type

[**OperationStatusListJinferModelCompanion**](OperationStatusListJinferModelCompanion.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="getJinferCachedModels"></a>
# **getJinferCachedModels**
> [JinferCachedModel] getJinferCachedModels(opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferModelsHubControllerApi();
let opts = { 
  'kind': "kind_example" // String | 
};
apiInstance.getJinferCachedModels(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **kind** | **String**|  | [optional] 

### Return type

[**[JinferCachedModel]**](JinferCachedModel.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferCatalogModels"></a>
# **getJinferCatalogModels**
> [JinferCatalogModel] getJinferCatalogModels(opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferModelsHubControllerApi();
let opts = { 
  'kind': "kind_example" // String | 
};
apiInstance.getJinferCatalogModels(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **kind** | **String**|  | [optional] 

### Return type

[**[JinferCatalogModel]**](JinferCatalogModel.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferDownloadStatus"></a>
# **getJinferDownloadStatus**
> JinferDownloadStatus getJinferDownloadStatus(kind, ref)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferModelsHubControllerApi();
let kind = "kind_example"; // String | 
let ref = "ref_example"; // String | 

apiInstance.getJinferDownloadStatus(kind, ref).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **kind** | **String**|  | 
 **ref** | **String**|  | 

### Return type

[**JinferDownloadStatus**](JinferDownloadStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferDownloads"></a>
# **getJinferDownloads**
> [JinferDownloadStatus] getJinferDownloads()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferModelsHubControllerApi();
apiInstance.getJinferDownloads().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[JinferDownloadStatus]**](JinferDownloadStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferRepositoryFiles"></a>
# **getJinferRepositoryFiles**
> OperationStatusListJinferRemoteFile getJinferRepositoryFiles(kind, repository, opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferModelsHubControllerApi();
let kind = "kind_example"; // String | 
let repository = "repository_example"; // String | 
let opts = { 
  'secretCode': "secretCode_example" // String | 
};
apiInstance.getJinferRepositoryFiles(kind, repository, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **kind** | **String**|  | 
 **repository** | **String**|  | 
 **secretCode** | **String**|  | [optional] 

### Return type

[**OperationStatusListJinferRemoteFile**](OperationStatusListJinferRemoteFile.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferRuntimeInfo"></a>
# **getJinferRuntimeInfo**
> JinferRuntimeInfo getJinferRuntimeInfo()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferModelsHubControllerApi();
apiInstance.getJinferRuntimeInfo().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**JinferRuntimeInfo**](JinferRuntimeInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="removeJinferCachedModel"></a>
# **removeJinferCachedModel**
> OperationStatusBoolean removeJinferCachedModel(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferModelsHubControllerApi();
let body = new BrainClient.JinferDownloadRequest(); // JinferDownloadRequest | 

apiInstance.removeJinferCachedModel(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**JinferDownloadRequest**](JinferDownloadRequest.md)|  | 

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="searchJinferHubModels"></a>
# **searchJinferHubModels**
> OperationStatusJinferHubSearchPage searchJinferHubModels(kind, opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferModelsHubControllerApi();
let kind = "kind_example"; // String | 
let opts = { 
  'filter': "filter_example", // String | 
  'page': 0, // Number | 
  'secretCode': "secretCode_example" // String | 
};
apiInstance.searchJinferHubModels(kind, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **kind** | **String**|  | 
 **filter** | **String**|  | [optional] 
 **page** | **Number**|  | [optional] [default to 0]
 **secretCode** | **String**|  | [optional] 

### Return type

[**OperationStatusJinferHubSearchPage**](OperationStatusJinferHubSearchPage.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="startJinferDownload"></a>
# **startJinferDownload**
> OperationStatusJinferDownloadStatus startJinferDownload(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferModelsHubControllerApi();
let body = new BrainClient.JinferDownloadRequest(); // JinferDownloadRequest | 

apiInstance.startJinferDownload(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**JinferDownloadRequest**](JinferDownloadRequest.md)|  | 

### Return type

[**OperationStatusJinferDownloadStatus**](OperationStatusJinferDownloadStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

