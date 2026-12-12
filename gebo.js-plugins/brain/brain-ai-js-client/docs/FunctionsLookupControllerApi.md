# BrainClient.FunctionsLookupControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**getAIToolsAndResourcesLibraryType**](FunctionsLookupControllerApi.md#getAIToolsAndResourcesLibraryType) | **GET** /api/admin/FunctionsLookupController/getAIToolsAndResourcesLibraryType | 
[**getAllFunctions**](FunctionsLookupControllerApi.md#getAllFunctions) | **GET** /api/admin/FunctionsLookupController/getAllFunctions | 
[**getAllFunctionsTree**](FunctionsLookupControllerApi.md#getAllFunctionsTree) | **GET** /api/admin/FunctionsLookupController/getAllFunctionsTree | 
[**getAllLocalFunctions**](FunctionsLookupControllerApi.md#getAllLocalFunctions) | **GET** /api/admin/FunctionsLookupController/getAllLocalFunctions | 
[**getAllLocalFunctionsTree**](FunctionsLookupControllerApi.md#getAllLocalFunctionsTree) | **GET** /api/admin/FunctionsLookupController/getAllLocalFunctionsTree | 
[**getToolSourceInfos**](FunctionsLookupControllerApi.md#getToolSourceInfos) | **GET** /api/admin/FunctionsLookupController/getToolSourceInfos | 

<a name="getAIToolsAndResourcesLibraryType"></a>
# **getAIToolsAndResourcesLibraryType**
> [AIToolsAndResourcesLibraryType] getAIToolsAndResourcesLibraryType()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.FunctionsLookupControllerApi();
apiInstance.getAIToolsAndResourcesLibraryType().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[AIToolsAndResourcesLibraryType]**](AIToolsAndResourcesLibraryType.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getAllFunctions"></a>
# **getAllFunctions**
> [GLookupEntry] getAllFunctions()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.FunctionsLookupControllerApi();
apiInstance.getAllFunctions().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GLookupEntry]**](GLookupEntry.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getAllFunctionsTree"></a>
# **getAllFunctionsTree**
> [ToolCategoriesTree] getAllFunctionsTree(opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.FunctionsLookupControllerApi();
let opts = { 
  'ragContextFunctions': true // Boolean | 
};
apiInstance.getAllFunctionsTree(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **ragContextFunctions** | **Boolean**|  | [optional] 

### Return type

[**[ToolCategoriesTree]**](ToolCategoriesTree.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getAllLocalFunctions"></a>
# **getAllLocalFunctions**
> [GLookupEntry] getAllLocalFunctions()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.FunctionsLookupControllerApi();
apiInstance.getAllLocalFunctions().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GLookupEntry]**](GLookupEntry.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getAllLocalFunctionsTree"></a>
# **getAllLocalFunctionsTree**
> [ToolCategoriesTree] getAllLocalFunctionsTree(opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.FunctionsLookupControllerApi();
let opts = { 
  'ragContextFunctions': true // Boolean | 
};
apiInstance.getAllLocalFunctionsTree(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **ragContextFunctions** | **Boolean**|  | [optional] 

### Return type

[**[ToolCategoriesTree]**](ToolCategoriesTree.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getToolSourceInfos"></a>
# **getToolSourceInfos**
> [ToolSourceInfo] getToolSourceInfos()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.FunctionsLookupControllerApi();
apiInstance.getToolSourceInfos().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[ToolSourceInfo]**](ToolSourceInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

