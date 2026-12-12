# GeboAiClient.OpenAiDecisionModelsConfigurationControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteOpenAIDecisionModelConfig**](OpenAiDecisionModelsConfigurationControllerApi.md#deleteOpenAIDecisionModelConfig) | **POST** /api/admin/OpenAIDecisionModelsConfigurationController/deleteOpenAIDecisionModelConfig | 
[**findOpenAIDecisionModelConfigByCode**](OpenAiDecisionModelsConfigurationControllerApi.md#findOpenAIDecisionModelConfigByCode) | **GET** /api/admin/OpenAIDecisionModelsConfigurationController/findOpenAIDecisionModelConfigByCode | 
[**getOpenAIDecisionModels**](OpenAiDecisionModelsConfigurationControllerApi.md#getOpenAIDecisionModels) | **POST** /api/admin/OpenAIDecisionModelsConfigurationController/getOpenAIDecisionModels | 
[**insertOpenAIDecisionModelConfig**](OpenAiDecisionModelsConfigurationControllerApi.md#insertOpenAIDecisionModelConfig) | **POST** /api/admin/OpenAIDecisionModelsConfigurationController/insertOpenAIDecisionModelConfig | 
[**updateOpenAIDecisionModelConfig**](OpenAiDecisionModelsConfigurationControllerApi.md#updateOpenAIDecisionModelConfig) | **POST** /api/admin/OpenAIDecisionModelsConfigurationController/updateOpenAIDecisionModelConfig | 

<a name="deleteOpenAIDecisionModelConfig"></a>
# **deleteOpenAIDecisionModelConfig**
> OperationStatusBoolean deleteOpenAIDecisionModelConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenAiDecisionModelsConfigurationControllerApi();
let body = new GeboAiClient.GOpenAIDecisionModelConfig(); // GOpenAIDecisionModelConfig | 

apiInstance.deleteOpenAIDecisionModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GOpenAIDecisionModelConfig**](GOpenAIDecisionModelConfig.md)|  | 

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findOpenAIDecisionModelConfigByCode"></a>
# **findOpenAIDecisionModelConfigByCode**
> GOpenAIDecisionModelConfig findOpenAIDecisionModelConfigByCode(code)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenAiDecisionModelsConfigurationControllerApi();
let code = "code_example"; // String | 

apiInstance.findOpenAIDecisionModelConfigByCode(code).then((data) => {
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

[**GOpenAIDecisionModelConfig**](GOpenAIDecisionModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getOpenAIDecisionModels"></a>
# **getOpenAIDecisionModels**
> OperationStatusListGOpenAIDecisionModelChoice getOpenAIDecisionModels(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenAiDecisionModelsConfigurationControllerApi();
let body = new GeboAiClient.GOpenAIDecisionModelConfig(); // GOpenAIDecisionModelConfig | 

apiInstance.getOpenAIDecisionModels(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GOpenAIDecisionModelConfig**](GOpenAIDecisionModelConfig.md)|  | 

### Return type

[**OperationStatusListGOpenAIDecisionModelChoice**](OperationStatusListGOpenAIDecisionModelChoice.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertOpenAIDecisionModelConfig"></a>
# **insertOpenAIDecisionModelConfig**
> OperationStatusGOpenAIDecisionModelConfig insertOpenAIDecisionModelConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenAiDecisionModelsConfigurationControllerApi();
let body = new GeboAiClient.GOpenAIDecisionModelConfig(); // GOpenAIDecisionModelConfig | 

apiInstance.insertOpenAIDecisionModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GOpenAIDecisionModelConfig**](GOpenAIDecisionModelConfig.md)|  | 

### Return type

[**OperationStatusGOpenAIDecisionModelConfig**](OperationStatusGOpenAIDecisionModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateOpenAIDecisionModelConfig"></a>
# **updateOpenAIDecisionModelConfig**
> OperationStatusGOpenAIDecisionModelConfig updateOpenAIDecisionModelConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenAiDecisionModelsConfigurationControllerApi();
let body = new GeboAiClient.GOpenAIDecisionModelConfig(); // GOpenAIDecisionModelConfig | 

apiInstance.updateOpenAIDecisionModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GOpenAIDecisionModelConfig**](GOpenAIDecisionModelConfig.md)|  | 

### Return type

[**OperationStatusGOpenAIDecisionModelConfig**](OperationStatusGOpenAIDecisionModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

