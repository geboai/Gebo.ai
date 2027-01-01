# TextToSpeechModelsControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**checkTextToSpeechModelVoice**](TextToSpeechModelsControllerApi.md#checkTextToSpeechModelVoice) | **POST** /api/admin/TextToSpeechModelsController/checkTextToSpeechModelVoice | Tries again whether a configured text to speech model speaks
[**getRuntimeConfiguredTextToSpeechModels**](TextToSpeechModelsControllerApi.md#getRuntimeConfiguredTextToSpeechModels) | **GET** /api/admin/TextToSpeechModelsController/getRuntimeConfiguredTextToSpeechModels | 
[**getTextToSpeechModelTypes**](TextToSpeechModelsControllerApi.md#getTextToSpeechModelTypes) | **GET** /api/admin/TextToSpeechModelsController/getTextToSpeechModelTypes | 

<a name="checkTextToSpeechModelVoice"></a>
# **checkTextToSpeechModelVoice**
> OperationStatusGModelVoiceCheck checkTextToSpeechModelVoice(code)

Tries again whether a configured text to speech model speaks

### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.TextToSpeechModelsControllerApi;


TextToSpeechModelsControllerApi apiInstance = new TextToSpeechModelsControllerApi();
String code = "code_example"; // String | 
try {
    OperationStatusGModelVoiceCheck result = apiInstance.checkTextToSpeechModelVoice(code);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling TextToSpeechModelsControllerApi#checkTextToSpeechModelVoice");
    e.printStackTrace();
}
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

<a name="getRuntimeConfiguredTextToSpeechModels"></a>
# **getRuntimeConfiguredTextToSpeechModels**
> List&lt;ConfigurationEntryGBaseTextToSpeachModelConfig&gt; getRuntimeConfiguredTextToSpeechModels(modelTypeCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.TextToSpeechModelsControllerApi;


TextToSpeechModelsControllerApi apiInstance = new TextToSpeechModelsControllerApi();
String modelTypeCode = "modelTypeCode_example"; // String | 
try {
    List<ConfigurationEntryGBaseTextToSpeachModelConfig> result = apiInstance.getRuntimeConfiguredTextToSpeechModels(modelTypeCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling TextToSpeechModelsControllerApi#getRuntimeConfiguredTextToSpeechModels");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **modelTypeCode** | **String**|  | [optional]

### Return type

[**List&lt;ConfigurationEntryGBaseTextToSpeachModelConfig&gt;**](ConfigurationEntryGBaseTextToSpeachModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getTextToSpeechModelTypes"></a>
# **getTextToSpeechModelTypes**
> List&lt;GTextToSpeechModelType&gt; getTextToSpeechModelTypes()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.TextToSpeechModelsControllerApi;


TextToSpeechModelsControllerApi apiInstance = new TextToSpeechModelsControllerApi();
try {
    List<GTextToSpeechModelType> result = apiInstance.getTextToSpeechModelTypes();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling TextToSpeechModelsControllerApi#getTextToSpeechModelTypes");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**List&lt;GTextToSpeechModelType&gt;**](GTextToSpeechModelType.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

