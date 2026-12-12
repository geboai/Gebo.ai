# OpenApiServiceConfigControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteOpenApiServiceConfig**](OpenApiServiceConfigControllerApi.md#deleteOpenApiServiceConfig) | **DELETE** /api/admin/OpenApiServiceConfigController/deleteOpenApiServiceConfig | 
[**findOpenApiServiceConfigByCode**](OpenApiServiceConfigControllerApi.md#findOpenApiServiceConfigByCode) | **GET** /api/admin/OpenApiServiceConfigController/findOpenApiServiceConfigByCode | 
[**getOpenApiDefaultRequestTimeoutSeconds**](OpenApiServiceConfigControllerApi.md#getOpenApiDefaultRequestTimeoutSeconds) | **GET** /api/admin/OpenApiServiceConfigController/getOpenApiDefaultRequestTimeoutSeconds | 
[**insertOpenApiServiceConfig**](OpenApiServiceConfigControllerApi.md#insertOpenApiServiceConfig) | **POST** /api/admin/OpenApiServiceConfigController/insertOpenApiServiceConfig | 
[**listOpenApiServiceConfig**](OpenApiServiceConfigControllerApi.md#listOpenApiServiceConfig) | **POST** /api/admin/OpenApiServiceConfigController/listOpenApiServiceConfig | 
[**readOpenApiDescription**](OpenApiServiceConfigControllerApi.md#readOpenApiDescription) | **POST** /api/admin/OpenApiServiceConfigController/readOpenApiDescription | 
[**updateOpenApiServiceConfig**](OpenApiServiceConfigControllerApi.md#updateOpenApiServiceConfig) | **POST** /api/admin/OpenApiServiceConfigController/updateOpenApiServiceConfig | 

<a name="deleteOpenApiServiceConfig"></a>
# **deleteOpenApiServiceConfig**
> OperationStatusBoolean deleteOpenApiServiceConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.OpenApiServiceConfigControllerApi;


OpenApiServiceConfigControllerApi apiInstance = new OpenApiServiceConfigControllerApi();
OpenApiServiceConfig body = new OpenApiServiceConfig(); // OpenApiServiceConfig | 
try {
    OperationStatusBoolean result = apiInstance.deleteOpenApiServiceConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling OpenApiServiceConfigControllerApi#deleteOpenApiServiceConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**OpenApiServiceConfig**](OpenApiServiceConfig.md)|  |

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findOpenApiServiceConfigByCode"></a>
# **findOpenApiServiceConfigByCode**
> OperationStatusOpenApiServiceConfig findOpenApiServiceConfigByCode(code)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.OpenApiServiceConfigControllerApi;


OpenApiServiceConfigControllerApi apiInstance = new OpenApiServiceConfigControllerApi();
String code = "code_example"; // String | 
try {
    OperationStatusOpenApiServiceConfig result = apiInstance.findOpenApiServiceConfigByCode(code);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling OpenApiServiceConfigControllerApi#findOpenApiServiceConfigByCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **code** | **String**|  |

### Return type

[**OperationStatusOpenApiServiceConfig**](OperationStatusOpenApiServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getOpenApiDefaultRequestTimeoutSeconds"></a>
# **getOpenApiDefaultRequestTimeoutSeconds**
> Integer getOpenApiDefaultRequestTimeoutSeconds()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.OpenApiServiceConfigControllerApi;


OpenApiServiceConfigControllerApi apiInstance = new OpenApiServiceConfigControllerApi();
try {
    Integer result = apiInstance.getOpenApiDefaultRequestTimeoutSeconds();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling OpenApiServiceConfigControllerApi#getOpenApiDefaultRequestTimeoutSeconds");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

**Integer**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="insertOpenApiServiceConfig"></a>
# **insertOpenApiServiceConfig**
> OperationStatusOpenApiServiceConfig insertOpenApiServiceConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.OpenApiServiceConfigControllerApi;


OpenApiServiceConfigControllerApi apiInstance = new OpenApiServiceConfigControllerApi();
OpenApiServiceConfig body = new OpenApiServiceConfig(); // OpenApiServiceConfig | 
try {
    OperationStatusOpenApiServiceConfig result = apiInstance.insertOpenApiServiceConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling OpenApiServiceConfigControllerApi#insertOpenApiServiceConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**OpenApiServiceConfig**](OpenApiServiceConfig.md)|  |

### Return type

[**OperationStatusOpenApiServiceConfig**](OperationStatusOpenApiServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="listOpenApiServiceConfig"></a>
# **listOpenApiServiceConfig**
> PageOpenApiServiceConfig listOpenApiServiceConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.OpenApiServiceConfigControllerApi;


OpenApiServiceConfigControllerApi apiInstance = new OpenApiServiceConfigControllerApi();
DataPage body = new DataPage(); // DataPage | 
try {
    PageOpenApiServiceConfig result = apiInstance.listOpenApiServiceConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling OpenApiServiceConfigControllerApi#listOpenApiServiceConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**DataPage**](DataPage.md)|  |

### Return type

[**PageOpenApiServiceConfig**](PageOpenApiServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="readOpenApiDescription"></a>
# **readOpenApiDescription**
> OperationStatusOpenApiServiceConfig readOpenApiDescription(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.OpenApiServiceConfigControllerApi;


OpenApiServiceConfigControllerApi apiInstance = new OpenApiServiceConfigControllerApi();
OpenApiServiceConfig body = new OpenApiServiceConfig(); // OpenApiServiceConfig | 
try {
    OperationStatusOpenApiServiceConfig result = apiInstance.readOpenApiDescription(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling OpenApiServiceConfigControllerApi#readOpenApiDescription");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**OpenApiServiceConfig**](OpenApiServiceConfig.md)|  |

### Return type

[**OperationStatusOpenApiServiceConfig**](OperationStatusOpenApiServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateOpenApiServiceConfig"></a>
# **updateOpenApiServiceConfig**
> OperationStatusOpenApiServiceConfig updateOpenApiServiceConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.OpenApiServiceConfigControllerApi;


OpenApiServiceConfigControllerApi apiInstance = new OpenApiServiceConfigControllerApi();
OpenApiServiceConfig body = new OpenApiServiceConfig(); // OpenApiServiceConfig | 
try {
    OperationStatusOpenApiServiceConfig result = apiInstance.updateOpenApiServiceConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling OpenApiServiceConfigControllerApi#updateOpenApiServiceConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**OpenApiServiceConfig**](OpenApiServiceConfig.md)|  |

### Return type

[**OperationStatusOpenApiServiceConfig**](OperationStatusOpenApiServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

