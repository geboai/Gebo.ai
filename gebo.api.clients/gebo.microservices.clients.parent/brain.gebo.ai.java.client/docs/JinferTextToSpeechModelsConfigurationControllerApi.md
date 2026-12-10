# JinferTextToSpeechModelsConfigurationControllerApi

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
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferTextToSpeechModelsConfigurationControllerApi;


JinferTextToSpeechModelsConfigurationControllerApi apiInstance = new JinferTextToSpeechModelsConfigurationControllerApi();
GJinferTextToSpeechModelConfig body = new GJinferTextToSpeechModelConfig(); // GJinferTextToSpeechModelConfig | 
try {
    OperationStatusBoolean result = apiInstance.deleteJinferTextToSpeechModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferTextToSpeechModelsConfigurationControllerApi#deleteJinferTextToSpeechModelConfig");
    e.printStackTrace();
}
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
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferTextToSpeechModelsConfigurationControllerApi;


JinferTextToSpeechModelsConfigurationControllerApi apiInstance = new JinferTextToSpeechModelsConfigurationControllerApi();
String code = "code_example"; // String | 
try {
    GJinferTextToSpeechModelConfig result = apiInstance.findJinferTextToSpeechModelConfigByCode(code);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferTextToSpeechModelsConfigurationControllerApi#findJinferTextToSpeechModelConfigByCode");
    e.printStackTrace();
}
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
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferTextToSpeechModelsConfigurationControllerApi;


JinferTextToSpeechModelsConfigurationControllerApi apiInstance = new JinferTextToSpeechModelsConfigurationControllerApi();
GJinferTextToSpeechModelConfig body = new GJinferTextToSpeechModelConfig(); // GJinferTextToSpeechModelConfig | 
try {
    OperationStatusListGJinferTextToSpeechModelChoice result = apiInstance.getJinferTextToSpeechModels(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferTextToSpeechModelsConfigurationControllerApi#getJinferTextToSpeechModels");
    e.printStackTrace();
}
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
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferTextToSpeechModelsConfigurationControllerApi;


JinferTextToSpeechModelsConfigurationControllerApi apiInstance = new JinferTextToSpeechModelsConfigurationControllerApi();
GJinferTextToSpeechModelConfig body = new GJinferTextToSpeechModelConfig(); // GJinferTextToSpeechModelConfig | 
try {
    OperationStatusGJinferTextToSpeechModelConfig result = apiInstance.insertJinferTextToSpeechModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferTextToSpeechModelsConfigurationControllerApi#insertJinferTextToSpeechModelConfig");
    e.printStackTrace();
}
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
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferTextToSpeechModelsConfigurationControllerApi;


JinferTextToSpeechModelsConfigurationControllerApi apiInstance = new JinferTextToSpeechModelsConfigurationControllerApi();
GJinferTextToSpeechModelConfig body = new GJinferTextToSpeechModelConfig(); // GJinferTextToSpeechModelConfig | 
try {
    OperationStatusGJinferTextToSpeechModelConfig result = apiInstance.updateJinferTextToSpeechModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferTextToSpeechModelsConfigurationControllerApi#updateJinferTextToSpeechModelConfig");
    e.printStackTrace();
}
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

