# JinferDecisionModelsConfigurationControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteJinferDecisionModelConfig**](JinferDecisionModelsConfigurationControllerApi.md#deleteJinferDecisionModelConfig) | **POST** /api/admin/JinferDecisionModelsConfigurationController/deleteJinferDecisionModelConfig | 
[**findJinferDecisionModelConfigByCode**](JinferDecisionModelsConfigurationControllerApi.md#findJinferDecisionModelConfigByCode) | **GET** /api/admin/JinferDecisionModelsConfigurationController/findJinferDecisionModelConfigByCode | 
[**getJinferDecisionModels**](JinferDecisionModelsConfigurationControllerApi.md#getJinferDecisionModels) | **POST** /api/admin/JinferDecisionModelsConfigurationController/getJinferDecisionModels | 
[**insertJinferDecisionModelConfig**](JinferDecisionModelsConfigurationControllerApi.md#insertJinferDecisionModelConfig) | **POST** /api/admin/JinferDecisionModelsConfigurationController/insertJinferDecisionModelConfig | 
[**updateJinferDecisionModelConfig**](JinferDecisionModelsConfigurationControllerApi.md#updateJinferDecisionModelConfig) | **POST** /api/admin/JinferDecisionModelsConfigurationController/updateJinferDecisionModelConfig | 

<a name="deleteJinferDecisionModelConfig"></a>
# **deleteJinferDecisionModelConfig**
> OperationStatusBoolean deleteJinferDecisionModelConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferDecisionModelsConfigurationControllerApi;


JinferDecisionModelsConfigurationControllerApi apiInstance = new JinferDecisionModelsConfigurationControllerApi();
GJinferDecisionModelConfig body = new GJinferDecisionModelConfig(); // GJinferDecisionModelConfig | 
try {
    OperationStatusBoolean result = apiInstance.deleteJinferDecisionModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferDecisionModelsConfigurationControllerApi#deleteJinferDecisionModelConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferDecisionModelConfig**](GJinferDecisionModelConfig.md)|  |

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findJinferDecisionModelConfigByCode"></a>
# **findJinferDecisionModelConfigByCode**
> GJinferDecisionModelConfig findJinferDecisionModelConfigByCode(code)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferDecisionModelsConfigurationControllerApi;


JinferDecisionModelsConfigurationControllerApi apiInstance = new JinferDecisionModelsConfigurationControllerApi();
String code = "code_example"; // String | 
try {
    GJinferDecisionModelConfig result = apiInstance.findJinferDecisionModelConfigByCode(code);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferDecisionModelsConfigurationControllerApi#findJinferDecisionModelConfigByCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **code** | **String**|  |

### Return type

[**GJinferDecisionModelConfig**](GJinferDecisionModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferDecisionModels"></a>
# **getJinferDecisionModels**
> OperationStatusListGJinferDecisionModelChoice getJinferDecisionModels(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferDecisionModelsConfigurationControllerApi;


JinferDecisionModelsConfigurationControllerApi apiInstance = new JinferDecisionModelsConfigurationControllerApi();
GJinferDecisionModelConfig body = new GJinferDecisionModelConfig(); // GJinferDecisionModelConfig | 
try {
    OperationStatusListGJinferDecisionModelChoice result = apiInstance.getJinferDecisionModels(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferDecisionModelsConfigurationControllerApi#getJinferDecisionModels");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferDecisionModelConfig**](GJinferDecisionModelConfig.md)|  |

### Return type

[**OperationStatusListGJinferDecisionModelChoice**](OperationStatusListGJinferDecisionModelChoice.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertJinferDecisionModelConfig"></a>
# **insertJinferDecisionModelConfig**
> OperationStatusGJinferDecisionModelConfig insertJinferDecisionModelConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferDecisionModelsConfigurationControllerApi;


JinferDecisionModelsConfigurationControllerApi apiInstance = new JinferDecisionModelsConfigurationControllerApi();
GJinferDecisionModelConfig body = new GJinferDecisionModelConfig(); // GJinferDecisionModelConfig | 
try {
    OperationStatusGJinferDecisionModelConfig result = apiInstance.insertJinferDecisionModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferDecisionModelsConfigurationControllerApi#insertJinferDecisionModelConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferDecisionModelConfig**](GJinferDecisionModelConfig.md)|  |

### Return type

[**OperationStatusGJinferDecisionModelConfig**](OperationStatusGJinferDecisionModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateJinferDecisionModelConfig"></a>
# **updateJinferDecisionModelConfig**
> OperationStatusGJinferDecisionModelConfig updateJinferDecisionModelConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferDecisionModelsConfigurationControllerApi;


JinferDecisionModelsConfigurationControllerApi apiInstance = new JinferDecisionModelsConfigurationControllerApi();
GJinferDecisionModelConfig body = new GJinferDecisionModelConfig(); // GJinferDecisionModelConfig | 
try {
    OperationStatusGJinferDecisionModelConfig result = apiInstance.updateJinferDecisionModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferDecisionModelsConfigurationControllerApi#updateJinferDecisionModelConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferDecisionModelConfig**](GJinferDecisionModelConfig.md)|  |

### Return type

[**OperationStatusGJinferDecisionModelConfig**](OperationStatusGJinferDecisionModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

