# JinferChatModelsConfigurationControllerApi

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
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferChatModelsConfigurationControllerApi;


JinferChatModelsConfigurationControllerApi apiInstance = new JinferChatModelsConfigurationControllerApi();
GJinferChatModelConfig body = new GJinferChatModelConfig(); // GJinferChatModelConfig | 
try {
    OperationStatusBoolean result = apiInstance.deleteJinferChatModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferChatModelsConfigurationControllerApi#deleteJinferChatModelConfig");
    e.printStackTrace();
}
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
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferChatModelsConfigurationControllerApi;


JinferChatModelsConfigurationControllerApi apiInstance = new JinferChatModelsConfigurationControllerApi();
String code = "code_example"; // String | 
try {
    GJinferChatModelConfig result = apiInstance.findJinferChatModelConfigByCode(code);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferChatModelsConfigurationControllerApi#findJinferChatModelConfigByCode");
    e.printStackTrace();
}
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
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferChatModelsConfigurationControllerApi;


JinferChatModelsConfigurationControllerApi apiInstance = new JinferChatModelsConfigurationControllerApi();
GJinferChatModelConfig body = new GJinferChatModelConfig(); // GJinferChatModelConfig | 
try {
    OperationStatusListGJinferChatModelChoice result = apiInstance.getJinferChatModels(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferChatModelsConfigurationControllerApi#getJinferChatModels");
    e.printStackTrace();
}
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
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferChatModelsConfigurationControllerApi;


JinferChatModelsConfigurationControllerApi apiInstance = new JinferChatModelsConfigurationControllerApi();
GJinferChatModelConfig body = new GJinferChatModelConfig(); // GJinferChatModelConfig | 
try {
    OperationStatusGJinferChatModelConfig result = apiInstance.insertJinferChatModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferChatModelsConfigurationControllerApi#insertJinferChatModelConfig");
    e.printStackTrace();
}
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
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferChatModelsConfigurationControllerApi;


JinferChatModelsConfigurationControllerApi apiInstance = new JinferChatModelsConfigurationControllerApi();
GJinferChatModelConfig body = new GJinferChatModelConfig(); // GJinferChatModelConfig | 
try {
    OperationStatusGJinferChatModelConfig result = apiInstance.updateJinferChatModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferChatModelsConfigurationControllerApi#updateJinferChatModelConfig");
    e.printStackTrace();
}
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

