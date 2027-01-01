# BrainClient.ChatModelsControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**applyModelsMetadataInputModalities**](ChatModelsControllerApi.md#applyModelsMetadataInputModalities) | **POST** /api/admin/ChatModelsController/applyModelsMetadataInputModalities | 
[**checkChatModelHearing**](ChatModelsControllerApi.md#checkChatModelHearing) | **POST** /api/admin/ChatModelsController/checkChatModelHearing | Tries again whether a configured chat model hears a recording
[**getCarriedMediaTypes**](ChatModelsControllerApi.md#getCarriedMediaTypes) | **GET** /api/admin/ChatModelsController/getCarriedMediaTypes | 
[**getChatModelParametersSupport**](ChatModelsControllerApi.md#getChatModelParametersSupport) | **POST** /api/admin/ChatModelsController/getChatModelParametersSupport | What a chat model takes of temperature, top_p and thinking, as its integration sends them
[**getChatModelRolesSupport**](ChatModelsControllerApi.md#getChatModelRolesSupport) | **POST** /api/admin/ChatModelsController/getChatModelRolesSupport | The system roles some chat models may hold, as the models library tells
[**getChatModelTypes**](ChatModelsControllerApi.md#getChatModelTypes) | **GET** /api/admin/ChatModelsController/getChatModelTypes | 
[**getChatModelsInputs**](ChatModelsControllerApi.md#getChatModelsInputs) | **GET** /api/admin/ChatModelsController/getChatModelsInputs | 
[**getFileKindsSentToModels**](ChatModelsControllerApi.md#getFileKindsSentToModels) | **GET** /api/admin/ChatModelsController/getFileKindsSentToModels | 
[**getRuntimeConfiguredChatModels**](ChatModelsControllerApi.md#getRuntimeConfiguredChatModels) | **GET** /api/admin/ChatModelsController/getRuntimeConfiguredChatModels | 

<a name="applyModelsMetadataInputModalities"></a>
# **applyModelsMetadataInputModalities**
> OperationStatusListChatModelInputs applyModelsMetadataInputModalities()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ChatModelsControllerApi();
apiInstance.applyModelsMetadataInputModalities().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**OperationStatusListChatModelInputs**](OperationStatusListChatModelInputs.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="checkChatModelHearing"></a>
# **checkChatModelHearing**
> OperationStatusGModelVoiceCheck checkChatModelHearing(code)

Tries again whether a configured chat model hears a recording

### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ChatModelsControllerApi();
let code = "code_example"; // String | 

apiInstance.checkChatModelHearing(code).then((data) => {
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

[**OperationStatusGModelVoiceCheck**](OperationStatusGModelVoiceCheck.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getCarriedMediaTypes"></a>
# **getCarriedMediaTypes**
> GModelCarriedMediaTypes getCarriedMediaTypes(modelTypeCode, opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ChatModelsControllerApi();
let modelTypeCode = "modelTypeCode_example"; // String | 
let opts = { 
  'modelCode': "modelCode_example" // String | 
};
apiInstance.getCarriedMediaTypes(modelTypeCode, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **modelTypeCode** | **String**|  | 
 **modelCode** | **String**|  | [optional] 

### Return type

[**GModelCarriedMediaTypes**](GModelCarriedMediaTypes.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getChatModelParametersSupport"></a>
# **getChatModelParametersSupport**
> GChatModelParametersSupport getChatModelParametersSupport(body)

What a chat model takes of temperature, top_p and thinking, as its integration sends them

### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ChatModelsControllerApi();
let body = new BrainClient.GChatModelParametersSupportRequest(); // GChatModelParametersSupportRequest | 

apiInstance.getChatModelParametersSupport(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GChatModelParametersSupportRequest**](GChatModelParametersSupportRequest.md)|  | 

### Return type

[**GChatModelParametersSupport**](GChatModelParametersSupport.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="getChatModelRolesSupport"></a>
# **getChatModelRolesSupport**
> GChatModelRolesSupport getChatModelRolesSupport(body)

The system roles some chat models may hold, as the models library tells

### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ChatModelsControllerApi();
let body = new BrainClient.GChatModelRolesSupportRequest(); // GChatModelRolesSupportRequest | 

apiInstance.getChatModelRolesSupport(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GChatModelRolesSupportRequest**](GChatModelRolesSupportRequest.md)|  | 

### Return type

[**GChatModelRolesSupport**](GChatModelRolesSupport.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="getChatModelTypes"></a>
# **getChatModelTypes**
> [GChatModelType] getChatModelTypes()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ChatModelsControllerApi();
apiInstance.getChatModelTypes().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GChatModelType]**](GChatModelType.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getChatModelsInputs"></a>
# **getChatModelsInputs**
> [ChatModelInputs] getChatModelsInputs()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ChatModelsControllerApi();
apiInstance.getChatModelsInputs().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[ChatModelInputs]**](ChatModelInputs.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getFileKindsSentToModels"></a>
# **getFileKindsSentToModels**
> [&#x27;String&#x27;] getFileKindsSentToModels()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ChatModelsControllerApi();
apiInstance.getFileKindsSentToModels().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

**[&#x27;String&#x27;]**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getRuntimeConfiguredChatModels"></a>
# **getRuntimeConfiguredChatModels**
> [ConfigurationEntryGBaseChatModelConfig] getRuntimeConfiguredChatModels(opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ChatModelsControllerApi();
let opts = { 
  'modelTypeCode': "modelTypeCode_example" // String | 
};
apiInstance.getRuntimeConfiguredChatModels(opts).then((data) => {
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

[**[ConfigurationEntryGBaseChatModelConfig]**](ConfigurationEntryGBaseChatModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

