# JinferRankerModelsConfigurationControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteJinferRankerModelConfig**](JinferRankerModelsConfigurationControllerApi.md#deleteJinferRankerModelConfig) | **POST** /api/admin/JinferRankerModelsConfigurationController/deleteJinferRankerModelConfig | 
[**findJinferRankerModelConfigByCode**](JinferRankerModelsConfigurationControllerApi.md#findJinferRankerModelConfigByCode) | **GET** /api/admin/JinferRankerModelsConfigurationController/findJinferRankerModelConfigByCode | 
[**getJinferRankerModels**](JinferRankerModelsConfigurationControllerApi.md#getJinferRankerModels) | **POST** /api/admin/JinferRankerModelsConfigurationController/getJinferRankerModels | 
[**insertJinferRankerModelConfig**](JinferRankerModelsConfigurationControllerApi.md#insertJinferRankerModelConfig) | **POST** /api/admin/JinferRankerModelsConfigurationController/insertJinferRankerModelConfig | 
[**updateJinferRankerModelConfig**](JinferRankerModelsConfigurationControllerApi.md#updateJinferRankerModelConfig) | **POST** /api/admin/JinferRankerModelsConfigurationController/updateJinferRankerModelConfig | 

<a name="deleteJinferRankerModelConfig"></a>
# **deleteJinferRankerModelConfig**
> OperationStatusBoolean deleteJinferRankerModelConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferRankerModelsConfigurationControllerApi;


JinferRankerModelsConfigurationControllerApi apiInstance = new JinferRankerModelsConfigurationControllerApi();
GJinferRankerModelConfig body = new GJinferRankerModelConfig(); // GJinferRankerModelConfig | 
try {
    OperationStatusBoolean result = apiInstance.deleteJinferRankerModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferRankerModelsConfigurationControllerApi#deleteJinferRankerModelConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferRankerModelConfig**](GJinferRankerModelConfig.md)|  |

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findJinferRankerModelConfigByCode"></a>
# **findJinferRankerModelConfigByCode**
> GJinferRankerModelConfig findJinferRankerModelConfigByCode(code)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferRankerModelsConfigurationControllerApi;


JinferRankerModelsConfigurationControllerApi apiInstance = new JinferRankerModelsConfigurationControllerApi();
String code = "code_example"; // String | 
try {
    GJinferRankerModelConfig result = apiInstance.findJinferRankerModelConfigByCode(code);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferRankerModelsConfigurationControllerApi#findJinferRankerModelConfigByCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **code** | **String**|  |

### Return type

[**GJinferRankerModelConfig**](GJinferRankerModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferRankerModels"></a>
# **getJinferRankerModels**
> OperationStatusListGJinferRankerModelChoice getJinferRankerModels(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferRankerModelsConfigurationControllerApi;


JinferRankerModelsConfigurationControllerApi apiInstance = new JinferRankerModelsConfigurationControllerApi();
GJinferRankerModelConfig body = new GJinferRankerModelConfig(); // GJinferRankerModelConfig | 
try {
    OperationStatusListGJinferRankerModelChoice result = apiInstance.getJinferRankerModels(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferRankerModelsConfigurationControllerApi#getJinferRankerModels");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferRankerModelConfig**](GJinferRankerModelConfig.md)|  |

### Return type

[**OperationStatusListGJinferRankerModelChoice**](OperationStatusListGJinferRankerModelChoice.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertJinferRankerModelConfig"></a>
# **insertJinferRankerModelConfig**
> OperationStatusGJinferRankerModelConfig insertJinferRankerModelConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferRankerModelsConfigurationControllerApi;


JinferRankerModelsConfigurationControllerApi apiInstance = new JinferRankerModelsConfigurationControllerApi();
GJinferRankerModelConfig body = new GJinferRankerModelConfig(); // GJinferRankerModelConfig | 
try {
    OperationStatusGJinferRankerModelConfig result = apiInstance.insertJinferRankerModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferRankerModelsConfigurationControllerApi#insertJinferRankerModelConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferRankerModelConfig**](GJinferRankerModelConfig.md)|  |

### Return type

[**OperationStatusGJinferRankerModelConfig**](OperationStatusGJinferRankerModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateJinferRankerModelConfig"></a>
# **updateJinferRankerModelConfig**
> OperationStatusGJinferRankerModelConfig updateJinferRankerModelConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferRankerModelsConfigurationControllerApi;


JinferRankerModelsConfigurationControllerApi apiInstance = new JinferRankerModelsConfigurationControllerApi();
GJinferRankerModelConfig body = new GJinferRankerModelConfig(); // GJinferRankerModelConfig | 
try {
    OperationStatusGJinferRankerModelConfig result = apiInstance.updateJinferRankerModelConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferRankerModelsConfigurationControllerApi#updateJinferRankerModelConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GJinferRankerModelConfig**](GJinferRankerModelConfig.md)|  |

### Return type

[**OperationStatusGJinferRankerModelConfig**](OperationStatusGJinferRankerModelConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

