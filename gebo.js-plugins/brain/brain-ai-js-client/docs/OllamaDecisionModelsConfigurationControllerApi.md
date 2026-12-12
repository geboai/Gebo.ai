# BrainClient.OllamaDecisionModelsConfigurationControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteOllamaDecisionModelConfig**](OllamaDecisionModelsConfigurationControllerApi.md#deleteOllamaDecisionModelConfig) | **POST** /api/admin/OllamaDecisionModelsConfigurationController/deleteOllamaDecisionModelConfig | 
[**findOllamaDecisionModelConfigByCode**](OllamaDecisionModelsConfigurationControllerApi.md#findOllamaDecisionModelConfigByCode) | **GET** /api/admin/OllamaDecisionModelsConfigurationController/findOllamaDecisionModelConfigByCode | 
[**getOllamaDecisionModels**](OllamaDecisionModelsConfigurationControllerApi.md#getOllamaDecisionModels) | **POST** /api/admin/OllamaDecisionModelsConfigurationController/getOllamaDecisionModels | 
[**insertOllamaDecisionModelConfig**](OllamaDecisionModelsConfigurationControllerApi.md#insertOllamaDecisionModelConfig) | **POST** /api/admin/OllamaDecisionModelsConfigurationController/insertOllamaDecisionModelConfig | 
[**updateOllamaDecisionModelConfig**](OllamaDecisionModelsConfigurationControllerApi.md#updateOllamaDecisionModelConfig) | **POST** /api/admin/OllamaDecisionModelsConfigurationController/updateOllamaDecisionModelConfig | 

<a name="deleteOllamaDecisionModelConfig"></a>
# **deleteOllamaDecisionModelConfig**
> OperationStatusBoolean deleteOllamaDecisionModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.OllamaDecisionModelsConfigurationControllerApi();
let body = new BrainClient.GOllamaDecisionModelConfig(); // GOllamaDecisionModelConfig | 

apiInstance.deleteOllamaDecisionModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GOllamaDecisionModelConfig**](GOllamaDecisionModelConfig.md)|  | 

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findOllamaDecisionModelConfigByCode"></a>
# **findOllamaDecisionModelConfigByCode**
> GOllamaDecisionModelConfig findOllamaDecisionModelConfigByCode(code)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.OllamaDecisionModelsConfigurationControllerApi();
let code = "code_example"; // String | 

apiInstance.findOllamaDecisionModelConfigByCode(code).then((data) => {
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

[**GOllamaDecisionModelConfig**](GOllamaDecisionModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getOllamaDecisionModels"></a>
# **getOllamaDecisionModels**
> OperationStatusListGOllamaDecisionModelChoice getOllamaDecisionModels(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.OllamaDecisionModelsConfigurationControllerApi();
let body = new BrainClient.GOllamaDecisionModelConfig(); // GOllamaDecisionModelConfig | 

apiInstance.getOllamaDecisionModels(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GOllamaDecisionModelConfig**](GOllamaDecisionModelConfig.md)|  | 

### Return type

[**OperationStatusListGOllamaDecisionModelChoice**](OperationStatusListGOllamaDecisionModelChoice.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertOllamaDecisionModelConfig"></a>
# **insertOllamaDecisionModelConfig**
> OperationStatusGOllamaDecisionModelConfig insertOllamaDecisionModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.OllamaDecisionModelsConfigurationControllerApi();
let body = new BrainClient.GOllamaDecisionModelConfig(); // GOllamaDecisionModelConfig | 

apiInstance.insertOllamaDecisionModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GOllamaDecisionModelConfig**](GOllamaDecisionModelConfig.md)|  | 

### Return type

[**OperationStatusGOllamaDecisionModelConfig**](OperationStatusGOllamaDecisionModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateOllamaDecisionModelConfig"></a>
# **updateOllamaDecisionModelConfig**
> OperationStatusGOllamaDecisionModelConfig updateOllamaDecisionModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.OllamaDecisionModelsConfigurationControllerApi();
let body = new BrainClient.GOllamaDecisionModelConfig(); // GOllamaDecisionModelConfig | 

apiInstance.updateOllamaDecisionModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GOllamaDecisionModelConfig**](GOllamaDecisionModelConfig.md)|  | 

### Return type

[**OperationStatusGOllamaDecisionModelConfig**](OperationStatusGOllamaDecisionModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

