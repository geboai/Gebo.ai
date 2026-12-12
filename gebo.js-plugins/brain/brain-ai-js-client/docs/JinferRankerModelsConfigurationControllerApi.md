# BrainClient.JinferRankerModelsConfigurationControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteJinferRankerModelConfig**](JinferRankerModelsConfigurationControllerApi.md#deleteJinferRankerModelConfig) | **POST** /api/admin/JinferRankerModelsConfigurationController/deleteJinferRankerModelConfig | 
[**findJinferRankerModelConfigByCode**](JinferRankerModelsConfigurationControllerApi.md#findJinferRankerModelConfigByCode) | **GET** /api/admin/JinferRankerModelsConfigurationController/findJinferRankerModelConfigByCode | 
[**getJinferRankerModels**](JinferRankerModelsConfigurationControllerApi.md#getJinferRankerModels) | **POST** /api/admin/JinferRankerModelsConfigurationController/getJinferRankerModels | 
[**insertJinferRankerModelConfig**](JinferRankerModelsConfigurationControllerApi.md#insertJinferRankerModelConfig) | **POST** /api/admin/JinferRankerModelsConfigurationController/insertJinferRankerModelConfig | 
[**updateJinferRankerModelConfig**](JinferRankerModelsConfigurationControllerApi.md#updateJinferRankerModelConfig) | **POST** /api/admin/JinferRankerModelsConfigurationController/updateJinferRankerModelConfig | 

<a name="deleteJinferRankerModelConfig"></a>
# **deleteJinferRankerModelConfig**
> OperationStatusBoolean deleteJinferRankerModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferRankerModelsConfigurationControllerApi();
let body = new BrainClient.GJinferRankerModelConfig(); // GJinferRankerModelConfig | 

apiInstance.deleteJinferRankerModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferRankerModelConfig**](GJinferRankerModelConfig.md)|  | 

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findJinferRankerModelConfigByCode"></a>
# **findJinferRankerModelConfigByCode**
> GJinferRankerModelConfig findJinferRankerModelConfigByCode(code)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferRankerModelsConfigurationControllerApi();
let code = "code_example"; // String | 

apiInstance.findJinferRankerModelConfigByCode(code).then((data) => {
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

[**GJinferRankerModelConfig**](GJinferRankerModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferRankerModels"></a>
# **getJinferRankerModels**
> OperationStatusListGJinferRankerModelChoice getJinferRankerModels(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferRankerModelsConfigurationControllerApi();
let body = new BrainClient.GJinferRankerModelConfig(); // GJinferRankerModelConfig | 

apiInstance.getJinferRankerModels(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferRankerModelConfig**](GJinferRankerModelConfig.md)|  | 

### Return type

[**OperationStatusListGJinferRankerModelChoice**](OperationStatusListGJinferRankerModelChoice.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertJinferRankerModelConfig"></a>
# **insertJinferRankerModelConfig**
> OperationStatusGJinferRankerModelConfig insertJinferRankerModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferRankerModelsConfigurationControllerApi();
let body = new BrainClient.GJinferRankerModelConfig(); // GJinferRankerModelConfig | 

apiInstance.insertJinferRankerModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferRankerModelConfig**](GJinferRankerModelConfig.md)|  | 

### Return type

[**OperationStatusGJinferRankerModelConfig**](OperationStatusGJinferRankerModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateJinferRankerModelConfig"></a>
# **updateJinferRankerModelConfig**
> OperationStatusGJinferRankerModelConfig updateJinferRankerModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferRankerModelsConfigurationControllerApi();
let body = new BrainClient.GJinferRankerModelConfig(); // GJinferRankerModelConfig | 

apiInstance.updateJinferRankerModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferRankerModelConfig**](GJinferRankerModelConfig.md)|  | 

### Return type

[**OperationStatusGJinferRankerModelConfig**](OperationStatusGJinferRankerModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

