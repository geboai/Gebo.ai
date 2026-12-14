# SoapServiceConfigControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteSoapServiceConfig**](SoapServiceConfigControllerApi.md#deleteSoapServiceConfig) | **DELETE** /api/admin/SoapServiceConfigController/deleteSoapServiceConfig | 
[**findSoapServiceConfigByCode**](SoapServiceConfigControllerApi.md#findSoapServiceConfigByCode) | **GET** /api/admin/SoapServiceConfigController/findSoapServiceConfigByCode | 
[**getSoapDefaultRequestTimeoutSeconds**](SoapServiceConfigControllerApi.md#getSoapDefaultRequestTimeoutSeconds) | **GET** /api/admin/SoapServiceConfigController/getSoapDefaultRequestTimeoutSeconds | 
[**insertSoapServiceConfig**](SoapServiceConfigControllerApi.md#insertSoapServiceConfig) | **POST** /api/admin/SoapServiceConfigController/insertSoapServiceConfig | 
[**listSoapServiceConfig**](SoapServiceConfigControllerApi.md#listSoapServiceConfig) | **POST** /api/admin/SoapServiceConfigController/listSoapServiceConfig | 
[**readSoapDescription**](SoapServiceConfigControllerApi.md#readSoapDescription) | **POST** /api/admin/SoapServiceConfigController/readSoapDescription | 
[**updateSoapServiceConfig**](SoapServiceConfigControllerApi.md#updateSoapServiceConfig) | **POST** /api/admin/SoapServiceConfigController/updateSoapServiceConfig | 

<a name="deleteSoapServiceConfig"></a>
# **deleteSoapServiceConfig**
> OperationStatusBoolean deleteSoapServiceConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.SoapServiceConfigControllerApi;


SoapServiceConfigControllerApi apiInstance = new SoapServiceConfigControllerApi();
SoapServiceConfig body = new SoapServiceConfig(); // SoapServiceConfig | 
try {
    OperationStatusBoolean result = apiInstance.deleteSoapServiceConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling SoapServiceConfigControllerApi#deleteSoapServiceConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**SoapServiceConfig**](SoapServiceConfig.md)|  |

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findSoapServiceConfigByCode"></a>
# **findSoapServiceConfigByCode**
> OperationStatusSoapServiceConfig findSoapServiceConfigByCode(code)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.SoapServiceConfigControllerApi;


SoapServiceConfigControllerApi apiInstance = new SoapServiceConfigControllerApi();
String code = "code_example"; // String | 
try {
    OperationStatusSoapServiceConfig result = apiInstance.findSoapServiceConfigByCode(code);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling SoapServiceConfigControllerApi#findSoapServiceConfigByCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **code** | **String**|  |

### Return type

[**OperationStatusSoapServiceConfig**](OperationStatusSoapServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getSoapDefaultRequestTimeoutSeconds"></a>
# **getSoapDefaultRequestTimeoutSeconds**
> Integer getSoapDefaultRequestTimeoutSeconds()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.SoapServiceConfigControllerApi;


SoapServiceConfigControllerApi apiInstance = new SoapServiceConfigControllerApi();
try {
    Integer result = apiInstance.getSoapDefaultRequestTimeoutSeconds();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling SoapServiceConfigControllerApi#getSoapDefaultRequestTimeoutSeconds");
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

<a name="insertSoapServiceConfig"></a>
# **insertSoapServiceConfig**
> OperationStatusSoapServiceConfig insertSoapServiceConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.SoapServiceConfigControllerApi;


SoapServiceConfigControllerApi apiInstance = new SoapServiceConfigControllerApi();
SoapServiceConfig body = new SoapServiceConfig(); // SoapServiceConfig | 
try {
    OperationStatusSoapServiceConfig result = apiInstance.insertSoapServiceConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling SoapServiceConfigControllerApi#insertSoapServiceConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**SoapServiceConfig**](SoapServiceConfig.md)|  |

### Return type

[**OperationStatusSoapServiceConfig**](OperationStatusSoapServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="listSoapServiceConfig"></a>
# **listSoapServiceConfig**
> PageSoapServiceConfig listSoapServiceConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.SoapServiceConfigControllerApi;


SoapServiceConfigControllerApi apiInstance = new SoapServiceConfigControllerApi();
DataPage body = new DataPage(); // DataPage | 
try {
    PageSoapServiceConfig result = apiInstance.listSoapServiceConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling SoapServiceConfigControllerApi#listSoapServiceConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**DataPage**](DataPage.md)|  |

### Return type

[**PageSoapServiceConfig**](PageSoapServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="readSoapDescription"></a>
# **readSoapDescription**
> OperationStatusSoapServiceConfig readSoapDescription(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.SoapServiceConfigControllerApi;


SoapServiceConfigControllerApi apiInstance = new SoapServiceConfigControllerApi();
SoapServiceConfig body = new SoapServiceConfig(); // SoapServiceConfig | 
try {
    OperationStatusSoapServiceConfig result = apiInstance.readSoapDescription(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling SoapServiceConfigControllerApi#readSoapDescription");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**SoapServiceConfig**](SoapServiceConfig.md)|  |

### Return type

[**OperationStatusSoapServiceConfig**](OperationStatusSoapServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateSoapServiceConfig"></a>
# **updateSoapServiceConfig**
> OperationStatusSoapServiceConfig updateSoapServiceConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.SoapServiceConfigControllerApi;


SoapServiceConfigControllerApi apiInstance = new SoapServiceConfigControllerApi();
SoapServiceConfig body = new SoapServiceConfig(); // SoapServiceConfig | 
try {
    OperationStatusSoapServiceConfig result = apiInstance.updateSoapServiceConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling SoapServiceConfigControllerApi#updateSoapServiceConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**SoapServiceConfig**](SoapServiceConfig.md)|  |

### Return type

[**OperationStatusSoapServiceConfig**](OperationStatusSoapServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

