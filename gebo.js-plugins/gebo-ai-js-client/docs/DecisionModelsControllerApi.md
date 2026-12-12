# GeboAiClient.DecisionModelsControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**getDecisionModelTypes**](DecisionModelsControllerApi.md#getDecisionModelTypes) | **GET** /api/admin/DecisionModelsController/getDecisionModelTypes | 
[**getRuntimeConfiguredDecisionModels**](DecisionModelsControllerApi.md#getRuntimeConfiguredDecisionModels) | **GET** /api/admin/DecisionModelsController/getRuntimeConfiguredDecisionModels | 

<a name="getDecisionModelTypes"></a>
# **getDecisionModelTypes**
> [GDecisionModelType] getDecisionModelTypes()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.DecisionModelsControllerApi();
apiInstance.getDecisionModelTypes().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GDecisionModelType]**](GDecisionModelType.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getRuntimeConfiguredDecisionModels"></a>
# **getRuntimeConfiguredDecisionModels**
> [ConfigurationEntryGBaseDecisionModelConfig] getRuntimeConfiguredDecisionModels(opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.DecisionModelsControllerApi();
let opts = { 
  'modelTypeCode': "modelTypeCode_example" // String | 
};
apiInstance.getRuntimeConfiguredDecisionModels(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **modelTypeCode** | **String**|  | [optional] 

### Return type

[**[ConfigurationEntryGBaseDecisionModelConfig]**](ConfigurationEntryGBaseDecisionModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

