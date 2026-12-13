# GitHubSystemsControllerApi

All URIs are relative to *http://localhost:13025/github*

Method | HTTP request | Description
------------- | ------------- | -------------
[**checkGitHubAddress**](GitHubSystemsControllerApi.md#checkGitHubAddress) | **POST** /api/admin/GitHubSystemsController/checkGitHubAddress | 
[**deleteGitHubEndpoint**](GitHubSystemsControllerApi.md#deleteGitHubEndpoint) | **POST** /api/admin/GitHubSystemsController/deleteGitHubEndpoint | 
[**deleteGitHubSystem**](GitHubSystemsControllerApi.md#deleteGitHubSystem) | **POST** /api/admin/GitHubSystemsController/deleteGitHubSystem | 
[**fastGitHubConfig**](GitHubSystemsControllerApi.md#fastGitHubConfig) | **POST** /api/admin/GitHubSystemsController/fastGitHubConfig | 
[**findGitHubEndpointByCode**](GitHubSystemsControllerApi.md#findGitHubEndpointByCode) | **GET** /api/admin/GitHubSystemsController/findGitHubEndpointByCode | 
[**findGitHubEndpointsByProject**](GitHubSystemsControllerApi.md#findGitHubEndpointsByProject) | **GET** /api/admin/GitHubSystemsController/findGitHubEndpointsByProject | 
[**findGitHubEndpointsByQbe**](GitHubSystemsControllerApi.md#findGitHubEndpointsByQbe) | **POST** /api/admin/GitHubSystemsController/findGitHubEndpointsByQbe | 
[**findGitHubSystemByCode**](GitHubSystemsControllerApi.md#findGitHubSystemByCode) | **GET** /api/admin/GitHubSystemsController/findGitHubSystemByCode | 
[**getGitHubSystemType**](GitHubSystemsControllerApi.md#getGitHubSystemType) | **GET** /api/admin/GitHubSystemsController/getGitHubSystemType | 
[**getGitHubSystems**](GitHubSystemsControllerApi.md#getGitHubSystems) | **GET** /api/admin/GitHubSystemsController/getGitHubSystems | 
[**insertGitHubEndpoint**](GitHubSystemsControllerApi.md#insertGitHubEndpoint) | **POST** /api/admin/GitHubSystemsController/insertGitHubEndpoint | 
[**insertGitHubSystem**](GitHubSystemsControllerApi.md#insertGitHubSystem) | **POST** /api/admin/GitHubSystemsController/insertGitHubSystem | 
[**publishGitHubEndpoint**](GitHubSystemsControllerApi.md#publishGitHubEndpoint) | **POST** /api/admin/GitHubSystemsController/publishGitHubEndpoint | 
[**testGitHubSystem**](GitHubSystemsControllerApi.md#testGitHubSystem) | **POST** /api/admin/GitHubSystemsController/testGitHubSystem | 
[**updateGitHubEndpoint**](GitHubSystemsControllerApi.md#updateGitHubEndpoint) | **POST** /api/admin/GitHubSystemsController/updateGitHubEndpoint | 
[**updateGitHubSystem**](GitHubSystemsControllerApi.md#updateGitHubSystem) | **POST** /api/admin/GitHubSystemsController/updateGitHubSystem | 

<a name="checkGitHubAddress"></a>
# **checkGitHubAddress**
> OperationStatusGitHubAddressCheck checkGitHubAddress(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubSystemsControllerApi;


GitHubSystemsControllerApi apiInstance = new GitHubSystemsControllerApi();
GitHubAddressCheckRequest body = new GitHubAddressCheckRequest(); // GitHubAddressCheckRequest | 
try {
    OperationStatusGitHubAddressCheck result = apiInstance.checkGitHubAddress(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubSystemsControllerApi#checkGitHubAddress");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GitHubAddressCheckRequest**](GitHubAddressCheckRequest.md)|  |

### Return type

[**OperationStatusGitHubAddressCheck**](OperationStatusGitHubAddressCheck.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="deleteGitHubEndpoint"></a>
# **deleteGitHubEndpoint**
> deleteGitHubEndpoint(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubSystemsControllerApi;


GitHubSystemsControllerApi apiInstance = new GitHubSystemsControllerApi();
GGitHubProjectEndpoint body = new GGitHubProjectEndpoint(); // GGitHubProjectEndpoint | 
try {
    apiInstance.deleteGitHubEndpoint(body);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubSystemsControllerApi#deleteGitHubEndpoint");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubProjectEndpoint**](GGitHubProjectEndpoint.md)|  |

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: Not defined

<a name="deleteGitHubSystem"></a>
# **deleteGitHubSystem**
> deleteGitHubSystem(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubSystemsControllerApi;


GitHubSystemsControllerApi apiInstance = new GitHubSystemsControllerApi();
GGitHubSystem body = new GGitHubSystem(); // GGitHubSystem | 
try {
    apiInstance.deleteGitHubSystem(body);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubSystemsControllerApi#deleteGitHubSystem");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubSystem**](GGitHubSystem.md)|  |

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: Not defined

<a name="fastGitHubConfig"></a>
# **fastGitHubConfig**
> OperationStatusGGitHubSystem fastGitHubConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubSystemsControllerApi;


GitHubSystemsControllerApi apiInstance = new GitHubSystemsControllerApi();
FastGitHubSystemInsertRequest body = new FastGitHubSystemInsertRequest(); // FastGitHubSystemInsertRequest | 
try {
    OperationStatusGGitHubSystem result = apiInstance.fastGitHubConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubSystemsControllerApi#fastGitHubConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**FastGitHubSystemInsertRequest**](FastGitHubSystemInsertRequest.md)|  |

### Return type

[**OperationStatusGGitHubSystem**](OperationStatusGGitHubSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findGitHubEndpointByCode"></a>
# **findGitHubEndpointByCode**
> GGitHubProjectEndpoint findGitHubEndpointByCode(code)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubSystemsControllerApi;


GitHubSystemsControllerApi apiInstance = new GitHubSystemsControllerApi();
String code = "code_example"; // String | 
try {
    GGitHubProjectEndpoint result = apiInstance.findGitHubEndpointByCode(code);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubSystemsControllerApi#findGitHubEndpointByCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **code** | **String**|  |

### Return type

[**GGitHubProjectEndpoint**](GGitHubProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findGitHubEndpointsByProject"></a>
# **findGitHubEndpointsByProject**
> List&lt;GGitHubProjectEndpoint&gt; findGitHubEndpointsByProject(parentProjectCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubSystemsControllerApi;


GitHubSystemsControllerApi apiInstance = new GitHubSystemsControllerApi();
String parentProjectCode = "parentProjectCode_example"; // String | 
try {
    List<GGitHubProjectEndpoint> result = apiInstance.findGitHubEndpointsByProject(parentProjectCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubSystemsControllerApi#findGitHubEndpointsByProject");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **parentProjectCode** | **String**|  |

### Return type

[**List&lt;GGitHubProjectEndpoint&gt;**](GGitHubProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findGitHubEndpointsByQbe"></a>
# **findGitHubEndpointsByQbe**
> List&lt;GGitHubProjectEndpoint&gt; findGitHubEndpointsByQbe(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubSystemsControllerApi;


GitHubSystemsControllerApi apiInstance = new GitHubSystemsControllerApi();
GGitHubProjectEndpoint body = new GGitHubProjectEndpoint(); // GGitHubProjectEndpoint | 
try {
    List<GGitHubProjectEndpoint> result = apiInstance.findGitHubEndpointsByQbe(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubSystemsControllerApi#findGitHubEndpointsByQbe");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubProjectEndpoint**](GGitHubProjectEndpoint.md)|  |

### Return type

[**List&lt;GGitHubProjectEndpoint&gt;**](GGitHubProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findGitHubSystemByCode"></a>
# **findGitHubSystemByCode**
> GGitHubSystem findGitHubSystemByCode(code)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubSystemsControllerApi;


GitHubSystemsControllerApi apiInstance = new GitHubSystemsControllerApi();
String code = "code_example"; // String | 
try {
    GGitHubSystem result = apiInstance.findGitHubSystemByCode(code);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubSystemsControllerApi#findGitHubSystemByCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **code** | **String**|  |

### Return type

[**GGitHubSystem**](GGitHubSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getGitHubSystemType"></a>
# **getGitHubSystemType**
> GContentManagementSystemType getGitHubSystemType()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubSystemsControllerApi;


GitHubSystemsControllerApi apiInstance = new GitHubSystemsControllerApi();
try {
    GContentManagementSystemType result = apiInstance.getGitHubSystemType();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubSystemsControllerApi#getGitHubSystemType");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**GContentManagementSystemType**](GContentManagementSystemType.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getGitHubSystems"></a>
# **getGitHubSystems**
> List&lt;GGitHubSystem&gt; getGitHubSystems()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubSystemsControllerApi;


GitHubSystemsControllerApi apiInstance = new GitHubSystemsControllerApi();
try {
    List<GGitHubSystem> result = apiInstance.getGitHubSystems();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubSystemsControllerApi#getGitHubSystems");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**List&lt;GGitHubSystem&gt;**](GGitHubSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="insertGitHubEndpoint"></a>
# **insertGitHubEndpoint**
> GGitHubProjectEndpoint insertGitHubEndpoint(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubSystemsControllerApi;


GitHubSystemsControllerApi apiInstance = new GitHubSystemsControllerApi();
GGitHubProjectEndpoint body = new GGitHubProjectEndpoint(); // GGitHubProjectEndpoint | 
try {
    GGitHubProjectEndpoint result = apiInstance.insertGitHubEndpoint(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubSystemsControllerApi#insertGitHubEndpoint");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubProjectEndpoint**](GGitHubProjectEndpoint.md)|  |

### Return type

[**GGitHubProjectEndpoint**](GGitHubProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertGitHubSystem"></a>
# **insertGitHubSystem**
> OperationStatusGGitHubSystem insertGitHubSystem(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubSystemsControllerApi;


GitHubSystemsControllerApi apiInstance = new GitHubSystemsControllerApi();
GGitHubSystem body = new GGitHubSystem(); // GGitHubSystem | 
try {
    OperationStatusGGitHubSystem result = apiInstance.insertGitHubSystem(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubSystemsControllerApi#insertGitHubSystem");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubSystem**](GGitHubSystem.md)|  |

### Return type

[**OperationStatusGGitHubSystem**](OperationStatusGGitHubSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="publishGitHubEndpoint"></a>
# **publishGitHubEndpoint**
> OperationStatusGJobStatus publishGitHubEndpoint(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubSystemsControllerApi;


GitHubSystemsControllerApi apiInstance = new GitHubSystemsControllerApi();
GGitHubProjectEndpoint body = new GGitHubProjectEndpoint(); // GGitHubProjectEndpoint | 
try {
    OperationStatusGJobStatus result = apiInstance.publishGitHubEndpoint(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubSystemsControllerApi#publishGitHubEndpoint");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubProjectEndpoint**](GGitHubProjectEndpoint.md)|  |

### Return type

[**OperationStatusGJobStatus**](OperationStatusGJobStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="testGitHubSystem"></a>
# **testGitHubSystem**
> OperationStatusGGitHubSystem testGitHubSystem(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubSystemsControllerApi;


GitHubSystemsControllerApi apiInstance = new GitHubSystemsControllerApi();
GGitHubSystem body = new GGitHubSystem(); // GGitHubSystem | 
try {
    OperationStatusGGitHubSystem result = apiInstance.testGitHubSystem(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubSystemsControllerApi#testGitHubSystem");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubSystem**](GGitHubSystem.md)|  |

### Return type

[**OperationStatusGGitHubSystem**](OperationStatusGGitHubSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateGitHubEndpoint"></a>
# **updateGitHubEndpoint**
> GGitHubProjectEndpoint updateGitHubEndpoint(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubSystemsControllerApi;


GitHubSystemsControllerApi apiInstance = new GitHubSystemsControllerApi();
GGitHubProjectEndpoint body = new GGitHubProjectEndpoint(); // GGitHubProjectEndpoint | 
try {
    GGitHubProjectEndpoint result = apiInstance.updateGitHubEndpoint(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubSystemsControllerApi#updateGitHubEndpoint");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubProjectEndpoint**](GGitHubProjectEndpoint.md)|  |

### Return type

[**GGitHubProjectEndpoint**](GGitHubProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateGitHubSystem"></a>
# **updateGitHubSystem**
> OperationStatusGGitHubSystem updateGitHubSystem(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubSystemsControllerApi;


GitHubSystemsControllerApi apiInstance = new GitHubSystemsControllerApi();
GGitHubSystem body = new GGitHubSystem(); // GGitHubSystem | 
try {
    OperationStatusGGitHubSystem result = apiInstance.updateGitHubSystem(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubSystemsControllerApi#updateGitHubSystem");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubSystem**](GGitHubSystem.md)|  |

### Return type

[**OperationStatusGGitHubSystem**](OperationStatusGGitHubSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

