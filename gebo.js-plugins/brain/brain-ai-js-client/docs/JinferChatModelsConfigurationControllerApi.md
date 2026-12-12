# BrainClient.JinferChatModelsConfigurationControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteJinferChatModelConfig**](JinferChatModelsConfigurationControllerApi.md#deleteJinferChatModelConfig) | **POST** /api/admin/JinferChatModelsConfigurationController/deleteJinferChatModelConfig | 
[**findJinferChatModelConfigByCode**](JinferChatModelsConfigurationControllerApi.md#findJinferChatModelConfigByCode) | **GET** /api/admin/JinferChatModelsConfigurationController/findJinferChatModelConfigByCode | 
[**getJinferChatModels**](JinferChatModelsConfigurationControllerApi.md#getJinferChatModels) | **POST** /api/admin/JinferChatModelsConfigurationController/getJinferChatModels | 
[**insertJinferChatModelConfig**](JinferChatModelsConfigurationControllerApi.md#insertJinferChatModelConfig) | **POST** /api/admin/JinferChatModelsConfigurationController/insertJinferChatModelConfig | 
[**updateJinferChatModelConfig**](JinferChatModelsConfigurationControllerApi.md#updateJinferChatModelConfig) | **POST** /api/admin/JinferChatModelsConfigurationController/updateJinferChatModelConfig | 

<a name="deleteJinferChatModelConfig"></a>
# **deleteJinferChatModelConfig**
> OperationStatusBoolean deleteJinferChatModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferChatModelsConfigurationControllerApi();
let body = new BrainClient.GJinferChatModelConfig(); // GJinferChatModelConfig | 

apiInstance.deleteJinferChatModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferChatModelConfig**](GJinferChatModelConfig.md)|  | 

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findJinferChatModelConfigByCode"></a>
# **findJinferChatModelConfigByCode**
> GJinferChatModelConfig findJinferChatModelConfigByCode(code)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferChatModelsConfigurationControllerApi();
let code = "code_example"; // String | 

apiInstance.findJinferChatModelConfigByCode(code).then((data) => {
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

[**GJinferChatModelConfig**](GJinferChatModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferChatModels"></a>
# **getJinferChatModels**
> OperationStatusListGJinferChatModelChoice getJinferChatModels(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferChatModelsConfigurationControllerApi();
let body = new BrainClient.GJinferChatModelConfig(); // GJinferChatModelConfig | 

apiInstance.getJinferChatModels(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferChatModelConfig**](GJinferChatModelConfig.md)|  | 

### Return type

[**OperationStatusListGJinferChatModelChoice**](OperationStatusListGJinferChatModelChoice.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertJinferChatModelConfig"></a>
# **insertJinferChatModelConfig**
> OperationStatusGJinferChatModelConfig insertJinferChatModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferChatModelsConfigurationControllerApi();
let body = new BrainClient.GJinferChatModelConfig(); // GJinferChatModelConfig | 

apiInstance.insertJinferChatModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferChatModelConfig**](GJinferChatModelConfig.md)|  | 

### Return type

[**OperationStatusGJinferChatModelConfig**](OperationStatusGJinferChatModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateJinferChatModelConfig"></a>
# **updateJinferChatModelConfig**
> OperationStatusGJinferChatModelConfig updateJinferChatModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.JinferChatModelsConfigurationControllerApi();
let body = new BrainClient.GJinferChatModelConfig(); // GJinferChatModelConfig | 

apiInstance.updateJinferChatModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferChatModelConfig**](GJinferChatModelConfig.md)|  | 

### Return type

[**OperationStatusGJinferChatModelConfig**](OperationStatusGJinferChatModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

