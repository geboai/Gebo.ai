# BrainClient.JinferTextToSpeechModelsConfigurationControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteJinferTextToSpeechModelConfig**](JinferTextToSpeechModelsConfigurationControllerApi.md#deleteJinferTextToSpeechModelConfig) | **POST** /api/admin/JinferTextToSpeechModelsConfigurationController/deleteJinferTextToSpeechModelConfig | 
[**findJinferTextToSpeechModelConfigByCode**](JinferTextToSpeechModelsConfigurationControllerApi.md#findJinferTextToSpeechModelConfigByCode) | **GET** /api/admin/JinferTextToSpeechModelsConfigurationController/findJinferTextToSpeechModelConfigByCode | 
[**getJinferTextToSpeechModels**](JinferTextToSpeechModelsConfigurationControllerApi.md#getJinferTextToSpeechModels) | **POST** /api/admin/JinferTextToSpeechModelsConfigurationController/getJinferTextToSpeechModels | 
[**insertJinferTextToSpeechModelConfig**](JinferTextToSpeechModelsConfigurationControllerApi.md#insertJinferTextToSpeechModelConfig) | **POST** /api/admin/JinferTextToSpeechModelsConfigurationController/insertJinferTextToSpeechModelConfig | 
[**updateJinferTextToSpeechModelConfig**](JinferTextToSpeechModelsConfigurationControllerApi.md#updateJinferTextToSpeechModelConfig) | **POST** /api/admin/JinferTextToSpeechModelsConfigurationController/updateJinferTextToSpeechModelConfig | 

<a name="deleteJinferTextToSpeechModelConfig"></a>
# **deleteJinferTextToSpeechModelConfig**
> OperationStatusBoolean deleteJinferTextToSpeechModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferTextToSpeechModelsConfigurationControllerApi();
let body = new BrainClient.GJinferTextToSpeechModelConfig(); // GJinferTextToSpeechModelConfig | 

apiInstance.deleteJinferTextToSpeechModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferTextToSpeechModelConfig**](GJinferTextToSpeechModelConfig.md)|  | 

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findJinferTextToSpeechModelConfigByCode"></a>
# **findJinferTextToSpeechModelConfigByCode**
> GJinferTextToSpeechModelConfig findJinferTextToSpeechModelConfigByCode(code)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferTextToSpeechModelsConfigurationControllerApi();
let code = "code_example"; // String | 

apiInstance.findJinferTextToSpeechModelConfigByCode(code).then((data) => {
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

[**GJinferTextToSpeechModelConfig**](GJinferTextToSpeechModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferTextToSpeechModels"></a>
# **getJinferTextToSpeechModels**
> OperationStatusListGJinferTextToSpeechModelChoice getJinferTextToSpeechModels(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferTextToSpeechModelsConfigurationControllerApi();
let body = new BrainClient.GJinferTextToSpeechModelConfig(); // GJinferTextToSpeechModelConfig | 

apiInstance.getJinferTextToSpeechModels(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferTextToSpeechModelConfig**](GJinferTextToSpeechModelConfig.md)|  | 

### Return type

[**OperationStatusListGJinferTextToSpeechModelChoice**](OperationStatusListGJinferTextToSpeechModelChoice.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertJinferTextToSpeechModelConfig"></a>
# **insertJinferTextToSpeechModelConfig**
> OperationStatusGJinferTextToSpeechModelConfig insertJinferTextToSpeechModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferTextToSpeechModelsConfigurationControllerApi();
let body = new BrainClient.GJinferTextToSpeechModelConfig(); // GJinferTextToSpeechModelConfig | 

apiInstance.insertJinferTextToSpeechModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferTextToSpeechModelConfig**](GJinferTextToSpeechModelConfig.md)|  | 

### Return type

[**OperationStatusGJinferTextToSpeechModelConfig**](OperationStatusGJinferTextToSpeechModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateJinferTextToSpeechModelConfig"></a>
# **updateJinferTextToSpeechModelConfig**
> OperationStatusGJinferTextToSpeechModelConfig updateJinferTextToSpeechModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferTextToSpeechModelsConfigurationControllerApi();
let body = new BrainClient.GJinferTextToSpeechModelConfig(); // GJinferTextToSpeechModelConfig | 

apiInstance.updateJinferTextToSpeechModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferTextToSpeechModelConfig**](GJinferTextToSpeechModelConfig.md)|  | 

### Return type

[**OperationStatusGJinferTextToSpeechModelConfig**](OperationStatusGJinferTextToSpeechModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

