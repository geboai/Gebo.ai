# JinferEmbeddingModelsConfigurationControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteJinferEmbeddingModelConfig**](JinferEmbeddingModelsConfigurationControllerApi.md#deleteJinferEmbeddingModelConfig) | **POST** /api/admin/JinferEmbeddingModelsConfigurationController/deleteJinferEmbeddingModelConfig | 
[**findJinferEmbeddingModelConfigByCode**](JinferEmbeddingModelsConfigurationControllerApi.md#findJinferEmbeddingModelConfigByCode) | **GET** /api/admin/JinferEmbeddingModelsConfigurationController/findJinferEmbeddingModelConfigByCode | 
[**getJinferEmbeddingModels**](JinferEmbeddingModelsConfigurationControllerApi.md#getJinferEmbeddingModels) | **POST** /api/admin/JinferEmbeddingModelsConfigurationController/getJinferEmbeddingModels | 
[**insertJinferEmbeddingModelConfig**](JinferEmbeddingModelsConfigurationControllerApi.md#insertJinferEmbeddingModelConfig) | **POST** /api/admin/JinferEmbeddingModelsConfigurationController/insertJinferEmbeddingModelConfig | 
[**updateJinferEmbeddingModelConfig**](JinferEmbeddingModelsConfigurationControllerApi.md#updateJinferEmbeddingModelConfig) | **POST** /api/admin/JinferEmbeddingModelsConfigurationController/updateJinferEmbeddingModelConfig | 

<a name="deleteJinferEmbeddingModelConfig"></a>
# **deleteJinferEmbeddingModelConfig**
> OperationStatusBoolean deleteJinferEmbeddingModelConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferEmbeddingModelsConfigurationControllerApi;


JinferEmbeddingModelsConfigurationControllerApi apiInstance = new JinferEmbeddingModelsConfigurationControllerApi();
GJinferEmbeddingModelConfig body = new GJinferEmbeddingModelConfig(); // GJinferEmbeddingModelConfig | 
try {
    OperationStatusBoolean result = apiInstance.deleteJinferEmbeddingModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferEmbeddingModelsConfigurationControllerApi#deleteJinferEmbeddingModelConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferEmbeddingModelConfig**](GJinferEmbeddingModelConfig.md)|  |

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findJinferEmbeddingModelConfigByCode"></a>
# **findJinferEmbeddingModelConfigByCode**
> GJinferEmbeddingModelConfig findJinferEmbeddingModelConfigByCode(code)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferEmbeddingModelsConfigurationControllerApi;


JinferEmbeddingModelsConfigurationControllerApi apiInstance = new JinferEmbeddingModelsConfigurationControllerApi();
String code = "code_example"; // String | 
try {
    GJinferEmbeddingModelConfig result = apiInstance.findJinferEmbeddingModelConfigByCode(code);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferEmbeddingModelsConfigurationControllerApi#findJinferEmbeddingModelConfigByCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **code** | **String**|  |

### Return type

[**GJinferEmbeddingModelConfig**](GJinferEmbeddingModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferEmbeddingModels"></a>
# **getJinferEmbeddingModels**
> OperationStatusListGJinferEmbeddingModelChoice getJinferEmbeddingModels(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferEmbeddingModelsConfigurationControllerApi;


JinferEmbeddingModelsConfigurationControllerApi apiInstance = new JinferEmbeddingModelsConfigurationControllerApi();
GJinferEmbeddingModelConfig body = new GJinferEmbeddingModelConfig(); // GJinferEmbeddingModelConfig | 
try {
    OperationStatusListGJinferEmbeddingModelChoice result = apiInstance.getJinferEmbeddingModels(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferEmbeddingModelsConfigurationControllerApi#getJinferEmbeddingModels");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferEmbeddingModelConfig**](GJinferEmbeddingModelConfig.md)|  |

### Return type

[**OperationStatusListGJinferEmbeddingModelChoice**](OperationStatusListGJinferEmbeddingModelChoice.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertJinferEmbeddingModelConfig"></a>
# **insertJinferEmbeddingModelConfig**
> OperationStatusGJinferEmbeddingModelConfig insertJinferEmbeddingModelConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferEmbeddingModelsConfigurationControllerApi;


JinferEmbeddingModelsConfigurationControllerApi apiInstance = new JinferEmbeddingModelsConfigurationControllerApi();
GJinferEmbeddingModelConfig body = new GJinferEmbeddingModelConfig(); // GJinferEmbeddingModelConfig | 
try {
    OperationStatusGJinferEmbeddingModelConfig result = apiInstance.insertJinferEmbeddingModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferEmbeddingModelsConfigurationControllerApi#insertJinferEmbeddingModelConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferEmbeddingModelConfig**](GJinferEmbeddingModelConfig.md)|  |

### Return type

[**OperationStatusGJinferEmbeddingModelConfig**](OperationStatusGJinferEmbeddingModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateJinferEmbeddingModelConfig"></a>
# **updateJinferEmbeddingModelConfig**
> OperationStatusGJinferEmbeddingModelConfig updateJinferEmbeddingModelConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferEmbeddingModelsConfigurationControllerApi;


JinferEmbeddingModelsConfigurationControllerApi apiInstance = new JinferEmbeddingModelsConfigurationControllerApi();
GJinferEmbeddingModelConfig body = new GJinferEmbeddingModelConfig(); // GJinferEmbeddingModelConfig | 
try {
    OperationStatusGJinferEmbeddingModelConfig result = apiInstance.updateJinferEmbeddingModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferEmbeddingModelsConfigurationControllerApi#updateJinferEmbeddingModelConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferEmbeddingModelConfig**](GJinferEmbeddingModelConfig.md)|  |

### Return type

[**OperationStatusGJinferEmbeddingModelConfig**](OperationStatusGJinferEmbeddingModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

