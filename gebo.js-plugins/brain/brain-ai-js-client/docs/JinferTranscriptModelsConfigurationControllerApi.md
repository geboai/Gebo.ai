# BrainClient.JinferTranscriptModelsConfigurationControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteJinferTranscriptModelConfig**](JinferTranscriptModelsConfigurationControllerApi.md#deleteJinferTranscriptModelConfig) | **POST** /api/admin/JinferTranscriptModelsConfigurationController/deleteJinferTranscriptModelConfig | 
[**findJinferTranscriptModelConfigByCode**](JinferTranscriptModelsConfigurationControllerApi.md#findJinferTranscriptModelConfigByCode) | **GET** /api/admin/JinferTranscriptModelsConfigurationController/findJinferTranscriptModelConfigByCode | 
[**getJinferTranscriptModels**](JinferTranscriptModelsConfigurationControllerApi.md#getJinferTranscriptModels) | **POST** /api/admin/JinferTranscriptModelsConfigurationController/getJinferTranscriptModels | 
[**insertJinferTranscriptModelConfig**](JinferTranscriptModelsConfigurationControllerApi.md#insertJinferTranscriptModelConfig) | **POST** /api/admin/JinferTranscriptModelsConfigurationController/insertJinferTranscriptModelConfig | 
[**updateJinferTranscriptModelConfig**](JinferTranscriptModelsConfigurationControllerApi.md#updateJinferTranscriptModelConfig) | **POST** /api/admin/JinferTranscriptModelsConfigurationController/updateJinferTranscriptModelConfig | 

<a name="deleteJinferTranscriptModelConfig"></a>
# **deleteJinferTranscriptModelConfig**
> OperationStatusBoolean deleteJinferTranscriptModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferTranscriptModelsConfigurationControllerApi();
let body = new BrainClient.GJinferTranscriptModelConfig(); // GJinferTranscriptModelConfig | 

apiInstance.deleteJinferTranscriptModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferTranscriptModelConfig**](GJinferTranscriptModelConfig.md)|  | 

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findJinferTranscriptModelConfigByCode"></a>
# **findJinferTranscriptModelConfigByCode**
> GJinferTranscriptModelConfig findJinferTranscriptModelConfigByCode(code)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferTranscriptModelsConfigurationControllerApi();
let code = "code_example"; // String | 

apiInstance.findJinferTranscriptModelConfigByCode(code).then((data) => {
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

[**GJinferTranscriptModelConfig**](GJinferTranscriptModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferTranscriptModels"></a>
# **getJinferTranscriptModels**
> OperationStatusListGJinferTranscriptModelChoice getJinferTranscriptModels(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferTranscriptModelsConfigurationControllerApi();
let body = new BrainClient.GJinferTranscriptModelConfig(); // GJinferTranscriptModelConfig | 

apiInstance.getJinferTranscriptModels(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferTranscriptModelConfig**](GJinferTranscriptModelConfig.md)|  | 

### Return type

[**OperationStatusListGJinferTranscriptModelChoice**](OperationStatusListGJinferTranscriptModelChoice.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertJinferTranscriptModelConfig"></a>
# **insertJinferTranscriptModelConfig**
> OperationStatusGJinferTranscriptModelConfig insertJinferTranscriptModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferTranscriptModelsConfigurationControllerApi();
let body = new BrainClient.GJinferTranscriptModelConfig(); // GJinferTranscriptModelConfig | 

apiInstance.insertJinferTranscriptModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferTranscriptModelConfig**](GJinferTranscriptModelConfig.md)|  | 

### Return type

[**OperationStatusGJinferTranscriptModelConfig**](OperationStatusGJinferTranscriptModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateJinferTranscriptModelConfig"></a>
# **updateJinferTranscriptModelConfig**
> OperationStatusGJinferTranscriptModelConfig updateJinferTranscriptModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferTranscriptModelsConfigurationControllerApi();
let body = new BrainClient.GJinferTranscriptModelConfig(); // GJinferTranscriptModelConfig | 

apiInstance.updateJinferTranscriptModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferTranscriptModelConfig**](GJinferTranscriptModelConfig.md)|  | 

### Return type

[**OperationStatusGJinferTranscriptModelConfig**](OperationStatusGJinferTranscriptModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

