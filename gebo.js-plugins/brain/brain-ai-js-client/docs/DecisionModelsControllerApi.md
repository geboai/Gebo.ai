# BrainClient.DecisionModelsControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**getDecisionModelTypes**](DecisionModelsControllerApi.md#getDecisionModelTypes) | **GET** /api/admin/DecisionModelsController/getDecisionModelTypes | 
[**getRuntimeConfiguredDecisionModels**](DecisionModelsControllerApi.md#getRuntimeConfiguredDecisionModels) | **GET** /api/admin/DecisionModelsController/getRuntimeConfiguredDecisionModels | 

<a name="getDecisionModelTypes"></a>
# **getDecisionModelTypes**
> [GDecisionModelType] getDecisionModelTypes()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.DecisionModelsControllerApi();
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
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.DecisionModelsControllerApi();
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

