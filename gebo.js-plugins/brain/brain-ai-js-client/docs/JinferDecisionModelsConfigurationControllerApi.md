# BrainClient.JinferDecisionModelsConfigurationControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteJinferDecisionModelConfig**](JinferDecisionModelsConfigurationControllerApi.md#deleteJinferDecisionModelConfig) | **POST** /api/admin/JinferDecisionModelsConfigurationController/deleteJinferDecisionModelConfig | 
[**findJinferDecisionModelConfigByCode**](JinferDecisionModelsConfigurationControllerApi.md#findJinferDecisionModelConfigByCode) | **GET** /api/admin/JinferDecisionModelsConfigurationController/findJinferDecisionModelConfigByCode | 
[**getJinferDecisionModels**](JinferDecisionModelsConfigurationControllerApi.md#getJinferDecisionModels) | **POST** /api/admin/JinferDecisionModelsConfigurationController/getJinferDecisionModels | 
[**insertJinferDecisionModelConfig**](JinferDecisionModelsConfigurationControllerApi.md#insertJinferDecisionModelConfig) | **POST** /api/admin/JinferDecisionModelsConfigurationController/insertJinferDecisionModelConfig | 
[**updateJinferDecisionModelConfig**](JinferDecisionModelsConfigurationControllerApi.md#updateJinferDecisionModelConfig) | **POST** /api/admin/JinferDecisionModelsConfigurationController/updateJinferDecisionModelConfig | 

<a name="deleteJinferDecisionModelConfig"></a>
# **deleteJinferDecisionModelConfig**
> OperationStatusBoolean deleteJinferDecisionModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferDecisionModelsConfigurationControllerApi();
let body = new BrainClient.GJinferDecisionModelConfig(); // GJinferDecisionModelConfig | 

apiInstance.deleteJinferDecisionModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferDecisionModelConfig**](GJinferDecisionModelConfig.md)|  | 

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findJinferDecisionModelConfigByCode"></a>
# **findJinferDecisionModelConfigByCode**
> GJinferDecisionModelConfig findJinferDecisionModelConfigByCode(code)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferDecisionModelsConfigurationControllerApi();
let code = "code_example"; // String | 

apiInstance.findJinferDecisionModelConfigByCode(code).then((data) => {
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

[**GJinferDecisionModelConfig**](GJinferDecisionModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferDecisionModels"></a>
# **getJinferDecisionModels**
> OperationStatusListGJinferDecisionModelChoice getJinferDecisionModels(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferDecisionModelsConfigurationControllerApi();
let body = new BrainClient.GJinferDecisionModelConfig(); // GJinferDecisionModelConfig | 

apiInstance.getJinferDecisionModels(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferDecisionModelConfig**](GJinferDecisionModelConfig.md)|  | 

### Return type

[**OperationStatusListGJinferDecisionModelChoice**](OperationStatusListGJinferDecisionModelChoice.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertJinferDecisionModelConfig"></a>
# **insertJinferDecisionModelConfig**
> OperationStatusGJinferDecisionModelConfig insertJinferDecisionModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferDecisionModelsConfigurationControllerApi();
let body = new BrainClient.GJinferDecisionModelConfig(); // GJinferDecisionModelConfig | 

apiInstance.insertJinferDecisionModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferDecisionModelConfig**](GJinferDecisionModelConfig.md)|  | 

### Return type

[**OperationStatusGJinferDecisionModelConfig**](OperationStatusGJinferDecisionModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateJinferDecisionModelConfig"></a>
# **updateJinferDecisionModelConfig**
> OperationStatusGJinferDecisionModelConfig updateJinferDecisionModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferDecisionModelsConfigurationControllerApi();
let body = new BrainClient.GJinferDecisionModelConfig(); // GJinferDecisionModelConfig | 

apiInstance.updateJinferDecisionModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferDecisionModelConfig**](GJinferDecisionModelConfig.md)|  | 

### Return type

[**OperationStatusGJinferDecisionModelConfig**](OperationStatusGJinferDecisionModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

