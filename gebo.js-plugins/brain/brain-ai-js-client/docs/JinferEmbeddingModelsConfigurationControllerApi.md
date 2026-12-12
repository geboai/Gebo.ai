# BrainClient.JinferEmbeddingModelsConfigurationControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteJinferEmbeddingModelConfig**](JinferEmbeddingModelsConfigurationControllerApi.md#deleteJinferEmbeddingModelConfig) | **POST** /api/admin/JinferEmbeddingModelsConfigurationController/deleteJinferEmbeddingModelConfig | 
[**findJinferEmbeddingModelConfigByCode**](JinferEmbeddingModelsConfigurationControllerApi.md#findJinferEmbeddingModelConfigByCode) | **GET** /api/admin/JinferEmbeddingModelsConfigurationController/findJinferEmbeddingModelConfigByCode | 
[**getJinferEmbeddingModels**](JinferEmbeddingModelsConfigurationControllerApi.md#getJinferEmbeddingModels) | **POST** /api/admin/JinferEmbeddingModelsConfigurationController/getJinferEmbeddingModels | 
[**insertJinferEmbeddingModelConfig**](JinferEmbeddingModelsConfigurationControllerApi.md#insertJinferEmbeddingModelConfig) | **POST** /api/admin/JinferEmbeddingModelsConfigurationController/insertJinferEmbeddingModelConfig | 
[**updateJinferEmbeddingModelConfig**](JinferEmbeddingModelsConfigurationControllerApi.md#updateJinferEmbeddingModelConfig) | **POST** /api/admin/JinferEmbeddingModelsConfigurationController/updateJinferEmbeddingModelConfig | 

<a name="deleteJinferEmbeddingModelConfig"></a>
# **deleteJinferEmbeddingModelConfig**
> OperationStatusBoolean deleteJinferEmbeddingModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferEmbeddingModelsConfigurationControllerApi();
let body = new BrainClient.GJinferEmbeddingModelConfig(); // GJinferEmbeddingModelConfig | 

apiInstance.deleteJinferEmbeddingModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferEmbeddingModelConfig**](GJinferEmbeddingModelConfig.md)|  | 

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findJinferEmbeddingModelConfigByCode"></a>
# **findJinferEmbeddingModelConfigByCode**
> GJinferEmbeddingModelConfig findJinferEmbeddingModelConfigByCode(code)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferEmbeddingModelsConfigurationControllerApi();
let code = "code_example"; // String | 

apiInstance.findJinferEmbeddingModelConfigByCode(code).then((data) => {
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

[**GJinferEmbeddingModelConfig**](GJinferEmbeddingModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferEmbeddingModels"></a>
# **getJinferEmbeddingModels**
> OperationStatusListGJinferEmbeddingModelChoice getJinferEmbeddingModels(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferEmbeddingModelsConfigurationControllerApi();
let body = new BrainClient.GJinferEmbeddingModelConfig(); // GJinferEmbeddingModelConfig | 

apiInstance.getJinferEmbeddingModels(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferEmbeddingModelConfig**](GJinferEmbeddingModelConfig.md)|  | 

### Return type

[**OperationStatusListGJinferEmbeddingModelChoice**](OperationStatusListGJinferEmbeddingModelChoice.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertJinferEmbeddingModelConfig"></a>
# **insertJinferEmbeddingModelConfig**
> OperationStatusGJinferEmbeddingModelConfig insertJinferEmbeddingModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferEmbeddingModelsConfigurationControllerApi();
let body = new BrainClient.GJinferEmbeddingModelConfig(); // GJinferEmbeddingModelConfig | 

apiInstance.insertJinferEmbeddingModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferEmbeddingModelConfig**](GJinferEmbeddingModelConfig.md)|  | 

### Return type

[**OperationStatusGJinferEmbeddingModelConfig**](OperationStatusGJinferEmbeddingModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateJinferEmbeddingModelConfig"></a>
# **updateJinferEmbeddingModelConfig**
> OperationStatusGJinferEmbeddingModelConfig updateJinferEmbeddingModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferEmbeddingModelsConfigurationControllerApi();
let body = new BrainClient.GJinferEmbeddingModelConfig(); // GJinferEmbeddingModelConfig | 

apiInstance.updateJinferEmbeddingModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferEmbeddingModelConfig**](GJinferEmbeddingModelConfig.md)|  | 

### Return type

[**OperationStatusGJinferEmbeddingModelConfig**](OperationStatusGJinferEmbeddingModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

