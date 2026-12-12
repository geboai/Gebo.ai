# NestdaddySearchConfigurationControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteGNestdaddySearchApiCredentials**](NestdaddySearchConfigurationControllerApi.md#deleteGNestdaddySearchApiCredentials) | **POST** /api/admin/NestdaddySearchConfigurationController/deleteGNestdaddySearchApiCredentials | 
[**fastInsertNestdaddySearchApiCredentials**](NestdaddySearchConfigurationControllerApi.md#fastInsertNestdaddySearchApiCredentials) | **POST** /api/admin/NestdaddySearchConfigurationController/fastInsertNestdaddySearchApiCredentials | 
[**getNestdaddySearchApiCredentials**](NestdaddySearchConfigurationControllerApi.md#getNestdaddySearchApiCredentials) | **GET** /api/admin/NestdaddySearchConfigurationController/getNestdaddySearchApiCredentials | 
[**getNestdaddySearchStatus**](NestdaddySearchConfigurationControllerApi.md#getNestdaddySearchStatus) | **GET** /api/admin/NestdaddySearchConfigurationController/getNestdaddySearchStatus | 
[**insertGNestdaddySearchApiCredentials**](NestdaddySearchConfigurationControllerApi.md#insertGNestdaddySearchApiCredentials) | **POST** /api/admin/NestdaddySearchConfigurationController/insertGNestdaddySearchApiCredentials | 
[**searchGNestdaddySearchApiCredentialsByCode**](NestdaddySearchConfigurationControllerApi.md#searchGNestdaddySearchApiCredentialsByCode) | **GET** /api/admin/NestdaddySearchConfigurationController/searchGNestdaddySearchApiCredentialsByCode | 
[**updateGNestdaddySearchApiCredentials**](NestdaddySearchConfigurationControllerApi.md#updateGNestdaddySearchApiCredentials) | **POST** /api/admin/NestdaddySearchConfigurationController/updateGNestdaddySearchApiCredentials | 

<a name="deleteGNestdaddySearchApiCredentials"></a>
# **deleteGNestdaddySearchApiCredentials**
> deleteGNestdaddySearchApiCredentials(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.NestdaddySearchConfigurationControllerApi;


NestdaddySearchConfigurationControllerApi apiInstance = new NestdaddySearchConfigurationControllerApi();
GNestdaddySearchApiCredentials body = new GNestdaddySearchApiCredentials(); // GNestdaddySearchApiCredentials | 
try {
    apiInstance.deleteGNestdaddySearchApiCredentials(body);
} catch (ApiException e) {
    System.err.println("Exception when calling NestdaddySearchConfigurationControllerApi#deleteGNestdaddySearchApiCredentials");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GNestdaddySearchApiCredentials**](GNestdaddySearchApiCredentials.md)|  |

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: Not defined

<a name="fastInsertNestdaddySearchApiCredentials"></a>
# **fastInsertNestdaddySearchApiCredentials**
> OperationStatusGNestdaddySearchApiCredentials fastInsertNestdaddySearchApiCredentials(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.NestdaddySearchConfigurationControllerApi;


NestdaddySearchConfigurationControllerApi apiInstance = new NestdaddySearchConfigurationControllerApi();
NestdaddySearchConfig body = new NestdaddySearchConfig(); // NestdaddySearchConfig | 
try {
    OperationStatusGNestdaddySearchApiCredentials result = apiInstance.fastInsertNestdaddySearchApiCredentials(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling NestdaddySearchConfigurationControllerApi#fastInsertNestdaddySearchApiCredentials");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**NestdaddySearchConfig**](NestdaddySearchConfig.md)|  |

### Return type

[**OperationStatusGNestdaddySearchApiCredentials**](OperationStatusGNestdaddySearchApiCredentials.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="getNestdaddySearchApiCredentials"></a>
# **getNestdaddySearchApiCredentials**
> List&lt;GNestdaddySearchApiCredentials&gt; getNestdaddySearchApiCredentials()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.NestdaddySearchConfigurationControllerApi;


NestdaddySearchConfigurationControllerApi apiInstance = new NestdaddySearchConfigurationControllerApi();
try {
    List<GNestdaddySearchApiCredentials> result = apiInstance.getNestdaddySearchApiCredentials();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling NestdaddySearchConfigurationControllerApi#getNestdaddySearchApiCredentials");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**List&lt;GNestdaddySearchApiCredentials&gt;**](GNestdaddySearchApiCredentials.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getNestdaddySearchStatus"></a>
# **getNestdaddySearchStatus**
> ComponentSetupStatus getNestdaddySearchStatus()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.NestdaddySearchConfigurationControllerApi;


NestdaddySearchConfigurationControllerApi apiInstance = new NestdaddySearchConfigurationControllerApi();
try {
    ComponentSetupStatus result = apiInstance.getNestdaddySearchStatus();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling NestdaddySearchConfigurationControllerApi#getNestdaddySearchStatus");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**ComponentSetupStatus**](ComponentSetupStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="insertGNestdaddySearchApiCredentials"></a>
# **insertGNestdaddySearchApiCredentials**
> OperationStatusGNestdaddySearchApiCredentials insertGNestdaddySearchApiCredentials(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.NestdaddySearchConfigurationControllerApi;


NestdaddySearchConfigurationControllerApi apiInstance = new NestdaddySearchConfigurationControllerApi();
GNestdaddySearchApiCredentials body = new GNestdaddySearchApiCredentials(); // GNestdaddySearchApiCredentials | 
try {
    OperationStatusGNestdaddySearchApiCredentials result = apiInstance.insertGNestdaddySearchApiCredentials(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling NestdaddySearchConfigurationControllerApi#insertGNestdaddySearchApiCredentials");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GNestdaddySearchApiCredentials**](GNestdaddySearchApiCredentials.md)|  |

### Return type

[**OperationStatusGNestdaddySearchApiCredentials**](OperationStatusGNestdaddySearchApiCredentials.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="searchGNestdaddySearchApiCredentialsByCode"></a>
# **searchGNestdaddySearchApiCredentialsByCode**
> GNestdaddySearchApiCredentials searchGNestdaddySearchApiCredentialsByCode(code)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.NestdaddySearchConfigurationControllerApi;


NestdaddySearchConfigurationControllerApi apiInstance = new NestdaddySearchConfigurationControllerApi();
String code = "code_example"; // String | 
try {
    GNestdaddySearchApiCredentials result = apiInstance.searchGNestdaddySearchApiCredentialsByCode(code);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling NestdaddySearchConfigurationControllerApi#searchGNestdaddySearchApiCredentialsByCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **code** | **String**|  |

### Return type

[**GNestdaddySearchApiCredentials**](GNestdaddySearchApiCredentials.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="updateGNestdaddySearchApiCredentials"></a>
# **updateGNestdaddySearchApiCredentials**
> OperationStatusGNestdaddySearchApiCredentials updateGNestdaddySearchApiCredentials(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.NestdaddySearchConfigurationControllerApi;


NestdaddySearchConfigurationControllerApi apiInstance = new NestdaddySearchConfigurationControllerApi();
GNestdaddySearchApiCredentials body = new GNestdaddySearchApiCredentials(); // GNestdaddySearchApiCredentials | 
try {
    OperationStatusGNestdaddySearchApiCredentials result = apiInstance.updateGNestdaddySearchApiCredentials(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling NestdaddySearchConfigurationControllerApi#updateGNestdaddySearchApiCredentials");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GNestdaddySearchApiCredentials**](GNestdaddySearchApiCredentials.md)|  |

### Return type

[**OperationStatusGNestdaddySearchApiCredentials**](OperationStatusGNestdaddySearchApiCredentials.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

