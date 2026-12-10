# JinferTranscriptModelsConfigurationControllerApi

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
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferTranscriptModelsConfigurationControllerApi;


JinferTranscriptModelsConfigurationControllerApi apiInstance = new JinferTranscriptModelsConfigurationControllerApi();
GJinferTranscriptModelConfig body = new GJinferTranscriptModelConfig(); // GJinferTranscriptModelConfig | 
try {
    OperationStatusBoolean result = apiInstance.deleteJinferTranscriptModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferTranscriptModelsConfigurationControllerApi#deleteJinferTranscriptModelConfig");
    e.printStackTrace();
}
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
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferTranscriptModelsConfigurationControllerApi;


JinferTranscriptModelsConfigurationControllerApi apiInstance = new JinferTranscriptModelsConfigurationControllerApi();
String code = "code_example"; // String | 
try {
    GJinferTranscriptModelConfig result = apiInstance.findJinferTranscriptModelConfigByCode(code);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferTranscriptModelsConfigurationControllerApi#findJinferTranscriptModelConfigByCode");
    e.printStackTrace();
}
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
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferTranscriptModelsConfigurationControllerApi;


JinferTranscriptModelsConfigurationControllerApi apiInstance = new JinferTranscriptModelsConfigurationControllerApi();
GJinferTranscriptModelConfig body = new GJinferTranscriptModelConfig(); // GJinferTranscriptModelConfig | 
try {
    OperationStatusListGJinferTranscriptModelChoice result = apiInstance.getJinferTranscriptModels(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferTranscriptModelsConfigurationControllerApi#getJinferTranscriptModels");
    e.printStackTrace();
}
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
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferTranscriptModelsConfigurationControllerApi;


JinferTranscriptModelsConfigurationControllerApi apiInstance = new JinferTranscriptModelsConfigurationControllerApi();
GJinferTranscriptModelConfig body = new GJinferTranscriptModelConfig(); // GJinferTranscriptModelConfig | 
try {
    OperationStatusGJinferTranscriptModelConfig result = apiInstance.insertJinferTranscriptModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferTranscriptModelsConfigurationControllerApi#insertJinferTranscriptModelConfig");
    e.printStackTrace();
}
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
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferTranscriptModelsConfigurationControllerApi;


JinferTranscriptModelsConfigurationControllerApi apiInstance = new JinferTranscriptModelsConfigurationControllerApi();
GJinferTranscriptModelConfig body = new GJinferTranscriptModelConfig(); // GJinferTranscriptModelConfig | 
try {
    OperationStatusGJinferTranscriptModelConfig result = apiInstance.updateJinferTranscriptModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferTranscriptModelsConfigurationControllerApi#updateJinferTranscriptModelConfig");
    e.printStackTrace();
}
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

