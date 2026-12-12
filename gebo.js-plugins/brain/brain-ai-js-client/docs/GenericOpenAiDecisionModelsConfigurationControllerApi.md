# BrainClient.GenericOpenAiDecisionModelsConfigurationControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteGenericOpenAIAPIDecisionModelConfig**](GenericOpenAiDecisionModelsConfigurationControllerApi.md#deleteGenericOpenAIAPIDecisionModelConfig) | **POST** /api/admin/GenericOpenAIDecisionModelsConfigurationController/deleteGenericOpenAIAPIDecisionModelConfig | 
[**findGenericOpenAIAPIDecisionModelConfigByCode**](GenericOpenAiDecisionModelsConfigurationControllerApi.md#findGenericOpenAIAPIDecisionModelConfigByCode) | **GET** /api/admin/GenericOpenAIDecisionModelsConfigurationController/findGenericOpenAIAPIDecisionModelConfigByCode | 
[**getGenericOpenAIAPIDecisionModels**](GenericOpenAiDecisionModelsConfigurationControllerApi.md#getGenericOpenAIAPIDecisionModels) | **POST** /api/admin/GenericOpenAIDecisionModelsConfigurationController/getGenericOpenAIAPIDecisionModels | 
[**getGenericOpenAIDecisionModelConfigs**](GenericOpenAiDecisionModelsConfigurationControllerApi.md#getGenericOpenAIDecisionModelConfigs) | **GET** /api/admin/GenericOpenAIDecisionModelsConfigurationController/getGenericOpenAIDecisionModelConfigs | 
[**getGenericOpenAIDecisionModelTypes**](GenericOpenAiDecisionModelsConfigurationControllerApi.md#getGenericOpenAIDecisionModelTypes) | **GET** /api/admin/GenericOpenAIDecisionModelsConfigurationController/getGenericOpenAIDecisionModelTypes | 
[**insertGenericOpenAIAPIDecisionModelConfig**](GenericOpenAiDecisionModelsConfigurationControllerApi.md#insertGenericOpenAIAPIDecisionModelConfig) | **POST** /api/admin/GenericOpenAIDecisionModelsConfigurationController/insertGenericOpenAIAPIDecisionModelConfig | 
[**updateGenericOpenAIAPIDecisionModelConfig**](GenericOpenAiDecisionModelsConfigurationControllerApi.md#updateGenericOpenAIAPIDecisionModelConfig) | **POST** /api/admin/GenericOpenAIDecisionModelsConfigurationController/updateGenericOpenAIAPIDecisionModelConfig | 

<a name="deleteGenericOpenAIAPIDecisionModelConfig"></a>
# **deleteGenericOpenAIAPIDecisionModelConfig**
> OperationStatusBoolean deleteGenericOpenAIAPIDecisionModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GenericOpenAiDecisionModelsConfigurationControllerApi();
let body = new BrainClient.GenericOpenAIAPIDecisionModelConfig(); // GenericOpenAIAPIDecisionModelConfig | 

apiInstance.deleteGenericOpenAIAPIDecisionModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GenericOpenAIAPIDecisionModelConfig**](GenericOpenAIAPIDecisionModelConfig.md)|  | 

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findGenericOpenAIAPIDecisionModelConfigByCode"></a>
# **findGenericOpenAIAPIDecisionModelConfigByCode**
> GenericOpenAIAPIDecisionModelConfig findGenericOpenAIAPIDecisionModelConfigByCode(code)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GenericOpenAiDecisionModelsConfigurationControllerApi();
let code = "code_example"; // String | 

apiInstance.findGenericOpenAIAPIDecisionModelConfigByCode(code).then((data) => {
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

[**GenericOpenAIAPIDecisionModelConfig**](GenericOpenAIAPIDecisionModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getGenericOpenAIAPIDecisionModels"></a>
# **getGenericOpenAIAPIDecisionModels**
> OperationStatusListGenericOpenAIAPIDecisionModelChoice getGenericOpenAIAPIDecisionModels(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GenericOpenAiDecisionModelsConfigurationControllerApi();
let body = new BrainClient.GenericOpenAIAPIDecisionModelConfig(); // GenericOpenAIAPIDecisionModelConfig | 

apiInstance.getGenericOpenAIAPIDecisionModels(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GenericOpenAIAPIDecisionModelConfig**](GenericOpenAIAPIDecisionModelConfig.md)|  | 

### Return type

[**OperationStatusListGenericOpenAIAPIDecisionModelChoice**](OperationStatusListGenericOpenAIAPIDecisionModelChoice.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="getGenericOpenAIDecisionModelConfigs"></a>
# **getGenericOpenAIDecisionModelConfigs**
> [GenericOpenAIAPIDecisionModelConfig] getGenericOpenAIDecisionModelConfigs()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GenericOpenAiDecisionModelsConfigurationControllerApi();
apiInstance.getGenericOpenAIDecisionModelConfigs().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GenericOpenAIAPIDecisionModelConfig]**](GenericOpenAIAPIDecisionModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getGenericOpenAIDecisionModelTypes"></a>
# **getGenericOpenAIDecisionModelTypes**
> [GenericOpenAIDecisionModelTypeConfig] getGenericOpenAIDecisionModelTypes()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GenericOpenAiDecisionModelsConfigurationControllerApi();
apiInstance.getGenericOpenAIDecisionModelTypes().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GenericOpenAIDecisionModelTypeConfig]**](GenericOpenAIDecisionModelTypeConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="insertGenericOpenAIAPIDecisionModelConfig"></a>
# **insertGenericOpenAIAPIDecisionModelConfig**
> OperationStatusGenericOpenAIAPIDecisionModelConfig insertGenericOpenAIAPIDecisionModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GenericOpenAiDecisionModelsConfigurationControllerApi();
let body = new BrainClient.GenericOpenAIAPIDecisionModelConfig(); // GenericOpenAIAPIDecisionModelConfig | 

apiInstance.insertGenericOpenAIAPIDecisionModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GenericOpenAIAPIDecisionModelConfig**](GenericOpenAIAPIDecisionModelConfig.md)|  | 

### Return type

[**OperationStatusGenericOpenAIAPIDecisionModelConfig**](OperationStatusGenericOpenAIAPIDecisionModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateGenericOpenAIAPIDecisionModelConfig"></a>
# **updateGenericOpenAIAPIDecisionModelConfig**
> OperationStatusGenericOpenAIAPIDecisionModelConfig updateGenericOpenAIAPIDecisionModelConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GenericOpenAiDecisionModelsConfigurationControllerApi();
let body = new BrainClient.GenericOpenAIAPIDecisionModelConfig(); // GenericOpenAIAPIDecisionModelConfig | 

apiInstance.updateGenericOpenAIAPIDecisionModelConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GenericOpenAIAPIDecisionModelConfig**](GenericOpenAIAPIDecisionModelConfig.md)|  | 

### Return type

[**OperationStatusGenericOpenAIAPIDecisionModelConfig**](OperationStatusGenericOpenAIAPIDecisionModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

