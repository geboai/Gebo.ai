# GeboAdminPromptsControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**copyPromptConfig**](GeboAdminPromptsControllerApi.md#copyPromptConfig) | **POST** /api/admin/GeboAdminPromptsController/copyPromptConfig | 
[**deletePromptConfig**](GeboAdminPromptsControllerApi.md#deletePromptConfig) | **POST** /api/admin/GeboAdminPromptsController/deletePromptConfig | 
[**findGPromptUseInfoByUseCode**](GeboAdminPromptsControllerApi.md#findGPromptUseInfoByUseCode) | **GET** /api/admin/GeboAdminPromptsController/findGPromptUseInfoByUseCode | 
[**findPromptConfigByAgentId**](GeboAdminPromptsControllerApi.md#findPromptConfigByAgentId) | **GET** /api/admin/GeboAdminPromptsController/findPromptConfigByAgentId | 
[**findPromptConfigByCode**](GeboAdminPromptsControllerApi.md#findPromptConfigByCode) | **GET** /api/admin/GeboAdminPromptsController/findPromptConfigByCode | 
[**getAllPromptConfigsLightList**](GeboAdminPromptsControllerApi.md#getAllPromptConfigsLightList) | **GET** /api/admin/GeboAdminPromptsController/getAllPromptConfigsLightList | 
[**getAllowedPromptPlaceholders**](GeboAdminPromptsControllerApi.md#getAllowedPromptPlaceholders) | **GET** /api/admin/GeboAdminPromptsController/getAllowedPromptPlaceholders | 
[**getKnownPromptPlaceholders**](GeboAdminPromptsControllerApi.md#getKnownPromptPlaceholders) | **GET** /api/admin/GeboAdminPromptsController/getKnownPromptPlaceholders | 
[**getPromptCategories**](GeboAdminPromptsControllerApi.md#getPromptCategories) | **GET** /api/admin/GeboAdminPromptsController/getPromptCategories | 
[**getPromptConfigByFilter**](GeboAdminPromptsControllerApi.md#getPromptConfigByFilter) | **POST** /api/admin/GeboAdminPromptsController/getPromptConfigByFilter | 
[**insertPromptConfig**](GeboAdminPromptsControllerApi.md#insertPromptConfig) | **POST** /api/admin/GeboAdminPromptsController/insertPromptConfig | 
[**isPromptTemplateEditingEnabled**](GeboAdminPromptsControllerApi.md#isPromptTemplateEditingEnabled) | **GET** /api/admin/GeboAdminPromptsController/isPromptTemplateEditingEnabled | 
[**updatePromptConfig**](GeboAdminPromptsControllerApi.md#updatePromptConfig) | **POST** /api/admin/GeboAdminPromptsController/updatePromptConfig | 

<a name="copyPromptConfig"></a>
# **copyPromptConfig**
> OperationStatusGPromptTemplateConfig copyPromptConfig(code, promptUse)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboAdminPromptsControllerApi;


GeboAdminPromptsControllerApi apiInstance = new GeboAdminPromptsControllerApi();
String code = "code_example"; // String | 
String promptUse = "promptUse_example"; // String | 
try {
    OperationStatusGPromptTemplateConfig result = apiInstance.copyPromptConfig(code, promptUse);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboAdminPromptsControllerApi#copyPromptConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **code** | **String**|  |
 **promptUse** | **String**|  |

### Return type

[**OperationStatusGPromptTemplateConfig**](OperationStatusGPromptTemplateConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="deletePromptConfig"></a>
# **deletePromptConfig**
> deletePromptConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboAdminPromptsControllerApi;


GeboAdminPromptsControllerApi apiInstance = new GeboAdminPromptsControllerApi();
GPromptTemplateConfig body = new GPromptTemplateConfig(); // GPromptTemplateConfig | 
try {
    apiInstance.deletePromptConfig(body);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboAdminPromptsControllerApi#deletePromptConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GPromptTemplateConfig**](GPromptTemplateConfig.md)|  |

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: Not defined

<a name="findGPromptUseInfoByUseCode"></a>
# **findGPromptUseInfoByUseCode**
> GPromptUseInfo findGPromptUseInfoByUseCode(useCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboAdminPromptsControllerApi;


GeboAdminPromptsControllerApi apiInstance = new GeboAdminPromptsControllerApi();
String useCode = "useCode_example"; // String | 
try {
    GPromptUseInfo result = apiInstance.findGPromptUseInfoByUseCode(useCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboAdminPromptsControllerApi#findGPromptUseInfoByUseCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **useCode** | **String**|  |

### Return type

[**GPromptUseInfo**](GPromptUseInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findPromptConfigByAgentId"></a>
# **findPromptConfigByAgentId**
> List&lt;GPromptTemplateConfig&gt; findPromptConfigByAgentId(agentId)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboAdminPromptsControllerApi;


GeboAdminPromptsControllerApi apiInstance = new GeboAdminPromptsControllerApi();
String agentId = "agentId_example"; // String | 
try {
    List<GPromptTemplateConfig> result = apiInstance.findPromptConfigByAgentId(agentId);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboAdminPromptsControllerApi#findPromptConfigByAgentId");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **agentId** | **String**|  |

### Return type

[**List&lt;GPromptTemplateConfig&gt;**](GPromptTemplateConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findPromptConfigByCode"></a>
# **findPromptConfigByCode**
> GPromptTemplateConfig findPromptConfigByCode(code)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboAdminPromptsControllerApi;


GeboAdminPromptsControllerApi apiInstance = new GeboAdminPromptsControllerApi();
String code = "code_example"; // String | 
try {
    GPromptTemplateConfig result = apiInstance.findPromptConfigByCode(code);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboAdminPromptsControllerApi#findPromptConfigByCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **code** | **String**|  |

### Return type

[**GPromptTemplateConfig**](GPromptTemplateConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getAllPromptConfigsLightList"></a>
# **getAllPromptConfigsLightList**
> List&lt;GPromptTemplateLightView&gt; getAllPromptConfigsLightList()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboAdminPromptsControllerApi;


GeboAdminPromptsControllerApi apiInstance = new GeboAdminPromptsControllerApi();
try {
    List<GPromptTemplateLightView> result = apiInstance.getAllPromptConfigsLightList();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboAdminPromptsControllerApi#getAllPromptConfigsLightList");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**List&lt;GPromptTemplateLightView&gt;**](GPromptTemplateLightView.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getAllowedPromptPlaceholders"></a>
# **getAllowedPromptPlaceholders**
> AllowedPromptPlaceholders getAllowedPromptPlaceholders(promptUse, agentPrompt)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboAdminPromptsControllerApi;


GeboAdminPromptsControllerApi apiInstance = new GeboAdminPromptsControllerApi();
String promptUse = "promptUse_example"; // String | 
Boolean agentPrompt = true; // Boolean | 
try {
    AllowedPromptPlaceholders result = apiInstance.getAllowedPromptPlaceholders(promptUse, agentPrompt);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboAdminPromptsControllerApi#getAllowedPromptPlaceholders");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **promptUse** | **String**|  |
 **agentPrompt** | **Boolean**|  | [optional]

### Return type

[**AllowedPromptPlaceholders**](AllowedPromptPlaceholders.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getKnownPromptPlaceholders"></a>
# **getKnownPromptPlaceholders**
> KnownPromptPlaceholders getKnownPromptPlaceholders()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboAdminPromptsControllerApi;


GeboAdminPromptsControllerApi apiInstance = new GeboAdminPromptsControllerApi();
try {
    KnownPromptPlaceholders result = apiInstance.getKnownPromptPlaceholders();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboAdminPromptsControllerApi#getKnownPromptPlaceholders");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**KnownPromptPlaceholders**](KnownPromptPlaceholders.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getPromptCategories"></a>
# **getPromptCategories**
> List&lt;String&gt; getPromptCategories()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboAdminPromptsControllerApi;


GeboAdminPromptsControllerApi apiInstance = new GeboAdminPromptsControllerApi();
try {
    List<String> result = apiInstance.getPromptCategories();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboAdminPromptsControllerApi#getPromptCategories");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

**List&lt;String&gt;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getPromptConfigByFilter"></a>
# **getPromptConfigByFilter**
> GPromptTemplateConfig getPromptConfigByFilter(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboAdminPromptsControllerApi;


GeboAdminPromptsControllerApi apiInstance = new GeboAdminPromptsControllerApi();
PromptFilter body = new PromptFilter(); // PromptFilter | 
try {
    GPromptTemplateConfig result = apiInstance.getPromptConfigByFilter(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboAdminPromptsControllerApi#getPromptConfigByFilter");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**PromptFilter**](PromptFilter.md)|  |

### Return type

[**GPromptTemplateConfig**](GPromptTemplateConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertPromptConfig"></a>
# **insertPromptConfig**
> GPromptTemplateConfig insertPromptConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboAdminPromptsControllerApi;


GeboAdminPromptsControllerApi apiInstance = new GeboAdminPromptsControllerApi();
GPromptTemplateConfig body = new GPromptTemplateConfig(); // GPromptTemplateConfig | 
try {
    GPromptTemplateConfig result = apiInstance.insertPromptConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboAdminPromptsControllerApi#insertPromptConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GPromptTemplateConfig**](GPromptTemplateConfig.md)|  |

### Return type

[**GPromptTemplateConfig**](GPromptTemplateConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="isPromptTemplateEditingEnabled"></a>
# **isPromptTemplateEditingEnabled**
> Boolean isPromptTemplateEditingEnabled()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboAdminPromptsControllerApi;


GeboAdminPromptsControllerApi apiInstance = new GeboAdminPromptsControllerApi();
try {
    Boolean result = apiInstance.isPromptTemplateEditingEnabled();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboAdminPromptsControllerApi#isPromptTemplateEditingEnabled");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

**Boolean**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="updatePromptConfig"></a>
# **updatePromptConfig**
> GPromptTemplateConfig updatePromptConfig(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboAdminPromptsControllerApi;


GeboAdminPromptsControllerApi apiInstance = new GeboAdminPromptsControllerApi();
GPromptTemplateConfig body = new GPromptTemplateConfig(); // GPromptTemplateConfig | 
try {
    GPromptTemplateConfig result = apiInstance.updatePromptConfig(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboAdminPromptsControllerApi#updatePromptConfig");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GPromptTemplateConfig**](GPromptTemplateConfig.md)|  |

### Return type

[**GPromptTemplateConfig**](GPromptTemplateConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

