# GitHubCodeSearchServiceControllerApi

All URIs are relative to *http://localhost:13025/github*

Method | HTTP request | Description
------------- | ------------- | -------------
[**restAggregateGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restAggregateGitHubCode) | **POST** /api/users/GitHubCodeSearchServiceController/aggregate | 
[**restCreateCustomTemplateParamsMapGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restCreateCustomTemplateParamsMapGitHubCode) | **POST** /api/users/GitHubCodeSearchServiceController/createCustomTemplateParamsMap | 
[**restExtractRelatedAnalisysReferencesGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restExtractRelatedAnalisysReferencesGitHubCode) | **POST** /api/users/GitHubCodeSearchServiceController/extractRelatedAnalisysReferences | 
[**restFindSystemByIdGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restFindSystemByIdGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/findSystemById | 
[**restFindSystemBySearchResultGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restFindSystemBySearchResultGitHubCode) | **POST** /api/users/GitHubCodeSearchServiceController/findSystemBySearchResult | 
[**restGetCachedCataloguesGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetCachedCataloguesGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getCachedCatalogues | 
[**restGetCataloguesListSampleGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetCataloguesListSampleGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getCataloguesListSample | 
[**restGetDescriptionGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetDescriptionGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getDescription | 
[**restGetIdGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetIdGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getId | 
[**restGetMessagingModuleIdGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetMessagingModuleIdGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getMessagingModuleId | 
[**restGetNativePromptTemplateUseCodeGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetNativePromptTemplateUseCodeGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getNativePromptTemplateUseCode | 
[**restGetProductIdGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetProductIdGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getProductId | 
[**restGetQueriesGenerationPromptUseCodeGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetQueriesGenerationPromptUseCodeGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getQueriesGenerationPromptUseCode | 
[**restGetSearchableSystemsGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetSearchableSystemsGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getSearchableSystems | 
[**restIsEnabledGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restIsEnabledGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/isEnabled | 
[**restNativeSearchGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restNativeSearchGitHubCode) | **POST** /api/users/GitHubCodeSearchServiceController/nativeSearch | 
[**restSearchGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restSearchGitHubCode) | **POST** /api/users/GitHubCodeSearchServiceController/search | 

<a name="restAggregateGitHubCode"></a>
# **restAggregateGitHubCode**
> GitHubResultsExtractionData restAggregateGitHubCode(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubCodeSearchServiceControllerApi;


GitHubCodeSearchServiceControllerApi apiInstance = new GitHubCodeSearchServiceControllerApi();
AggregateRequestBodyGitHubResultsExtractionData body = new AggregateRequestBodyGitHubResultsExtractionData(); // AggregateRequestBodyGitHubResultsExtractionData | 
try {
    GitHubResultsExtractionData result = apiInstance.restAggregateGitHubCode(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubCodeSearchServiceControllerApi#restAggregateGitHubCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**AggregateRequestBodyGitHubResultsExtractionData**](AggregateRequestBodyGitHubResultsExtractionData.md)|  |

### Return type

[**GitHubResultsExtractionData**](GitHubResultsExtractionData.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restCreateCustomTemplateParamsMapGitHubCode"></a>
# **restCreateCustomTemplateParamsMapGitHubCode**
> Map&lt;String, Object&gt; restCreateCustomTemplateParamsMapGitHubCode(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubCodeSearchServiceControllerApi;


GitHubCodeSearchServiceControllerApi apiInstance = new GitHubCodeSearchServiceControllerApi();
CustomTemplateParamsRequestBody body = new CustomTemplateParamsRequestBody(); // CustomTemplateParamsRequestBody | 
try {
    Map<String, Object> result = apiInstance.restCreateCustomTemplateParamsMapGitHubCode(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubCodeSearchServiceControllerApi#restCreateCustomTemplateParamsMapGitHubCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**CustomTemplateParamsRequestBody**](CustomTemplateParamsRequestBody.md)|  |

### Return type

**Map&lt;String, Object&gt;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restExtractRelatedAnalisysReferencesGitHubCode"></a>
# **restExtractRelatedAnalisysReferencesGitHubCode**
> SearchResultAnalisysOutcome restExtractRelatedAnalisysReferencesGitHubCode(body, systemId)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubCodeSearchServiceControllerApi;


GitHubCodeSearchServiceControllerApi apiInstance = new GitHubCodeSearchServiceControllerApi();
GitHubResultsExtractionData body = new GitHubResultsExtractionData(); // GitHubResultsExtractionData | 
String systemId = "systemId_example"; // String | 
try {
    SearchResultAnalisysOutcome result = apiInstance.restExtractRelatedAnalisysReferencesGitHubCode(body, systemId);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubCodeSearchServiceControllerApi#restExtractRelatedAnalisysReferencesGitHubCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GitHubResultsExtractionData**](GitHubResultsExtractionData.md)|  |
 **systemId** | **String**|  |

### Return type

[**SearchResultAnalisysOutcome**](SearchResultAnalisysOutcome.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restFindSystemByIdGitHubCode"></a>
# **restFindSystemByIdGitHubCode**
> SearchableSystemMetaData restFindSystemByIdGitHubCode(systemId)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubCodeSearchServiceControllerApi;


GitHubCodeSearchServiceControllerApi apiInstance = new GitHubCodeSearchServiceControllerApi();
String systemId = "systemId_example"; // String | 
try {
    SearchableSystemMetaData result = apiInstance.restFindSystemByIdGitHubCode(systemId);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubCodeSearchServiceControllerApi#restFindSystemByIdGitHubCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **systemId** | **String**|  |

### Return type

[**SearchableSystemMetaData**](SearchableSystemMetaData.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="restFindSystemBySearchResultGitHubCode"></a>
# **restFindSystemBySearchResultGitHubCode**
> SearchableSystemMetaData restFindSystemBySearchResultGitHubCode(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubCodeSearchServiceControllerApi;


GitHubCodeSearchServiceControllerApi apiInstance = new GitHubCodeSearchServiceControllerApi();
SearchResult body = new SearchResult(); // SearchResult | 
try {
    SearchableSystemMetaData result = apiInstance.restFindSystemBySearchResultGitHubCode(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubCodeSearchServiceControllerApi#restFindSystemBySearchResultGitHubCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**SearchResult**](SearchResult.md)|  |

### Return type

[**SearchableSystemMetaData**](SearchableSystemMetaData.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restGetCachedCataloguesGitHubCode"></a>
# **restGetCachedCataloguesGitHubCode**
> List&lt;CatalogueSample&gt; restGetCachedCataloguesGitHubCode(systemConfigurationCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubCodeSearchServiceControllerApi;


GitHubCodeSearchServiceControllerApi apiInstance = new GitHubCodeSearchServiceControllerApi();
String systemConfigurationCode = "systemConfigurationCode_example"; // String | 
try {
    List<CatalogueSample> result = apiInstance.restGetCachedCataloguesGitHubCode(systemConfigurationCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubCodeSearchServiceControllerApi#restGetCachedCataloguesGitHubCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **systemConfigurationCode** | **String**|  | [optional]

### Return type

[**List&lt;CatalogueSample&gt;**](CatalogueSample.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="restGetCataloguesListSampleGitHubCode"></a>
# **restGetCataloguesListSampleGitHubCode**
> List&lt;CatalogueSample&gt; restGetCataloguesListSampleGitHubCode(configurationCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubCodeSearchServiceControllerApi;


GitHubCodeSearchServiceControllerApi apiInstance = new GitHubCodeSearchServiceControllerApi();
String configurationCode = "configurationCode_example"; // String | 
try {
    List<CatalogueSample> result = apiInstance.restGetCataloguesListSampleGitHubCode(configurationCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubCodeSearchServiceControllerApi#restGetCataloguesListSampleGitHubCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **configurationCode** | **String**|  |

### Return type

[**List&lt;CatalogueSample&gt;**](CatalogueSample.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="restGetDescriptionGitHubCode"></a>
# **restGetDescriptionGitHubCode**
> String restGetDescriptionGitHubCode()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubCodeSearchServiceControllerApi;


GitHubCodeSearchServiceControllerApi apiInstance = new GitHubCodeSearchServiceControllerApi();
try {
    String result = apiInstance.restGetDescriptionGitHubCode();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubCodeSearchServiceControllerApi#restGetDescriptionGitHubCode");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

**String**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: */*

<a name="restGetIdGitHubCode"></a>
# **restGetIdGitHubCode**
> String restGetIdGitHubCode()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubCodeSearchServiceControllerApi;


GitHubCodeSearchServiceControllerApi apiInstance = new GitHubCodeSearchServiceControllerApi();
try {
    String result = apiInstance.restGetIdGitHubCode();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubCodeSearchServiceControllerApi#restGetIdGitHubCode");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

**String**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: */*

<a name="restGetMessagingModuleIdGitHubCode"></a>
# **restGetMessagingModuleIdGitHubCode**
> String restGetMessagingModuleIdGitHubCode()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubCodeSearchServiceControllerApi;


GitHubCodeSearchServiceControllerApi apiInstance = new GitHubCodeSearchServiceControllerApi();
try {
    String result = apiInstance.restGetMessagingModuleIdGitHubCode();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubCodeSearchServiceControllerApi#restGetMessagingModuleIdGitHubCode");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

**String**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: */*

<a name="restGetNativePromptTemplateUseCodeGitHubCode"></a>
# **restGetNativePromptTemplateUseCodeGitHubCode**
> String restGetNativePromptTemplateUseCodeGitHubCode()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubCodeSearchServiceControllerApi;


GitHubCodeSearchServiceControllerApi apiInstance = new GitHubCodeSearchServiceControllerApi();
try {
    String result = apiInstance.restGetNativePromptTemplateUseCodeGitHubCode();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubCodeSearchServiceControllerApi#restGetNativePromptTemplateUseCodeGitHubCode");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

**String**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: */*

<a name="restGetProductIdGitHubCode"></a>
# **restGetProductIdGitHubCode**
> String restGetProductIdGitHubCode()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubCodeSearchServiceControllerApi;


GitHubCodeSearchServiceControllerApi apiInstance = new GitHubCodeSearchServiceControllerApi();
try {
    String result = apiInstance.restGetProductIdGitHubCode();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubCodeSearchServiceControllerApi#restGetProductIdGitHubCode");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

**String**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: */*

<a name="restGetQueriesGenerationPromptUseCodeGitHubCode"></a>
# **restGetQueriesGenerationPromptUseCodeGitHubCode**
> String restGetQueriesGenerationPromptUseCodeGitHubCode()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubCodeSearchServiceControllerApi;


GitHubCodeSearchServiceControllerApi apiInstance = new GitHubCodeSearchServiceControllerApi();
try {
    String result = apiInstance.restGetQueriesGenerationPromptUseCodeGitHubCode();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubCodeSearchServiceControllerApi#restGetQueriesGenerationPromptUseCodeGitHubCode");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

**String**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: */*

<a name="restGetSearchableSystemsGitHubCode"></a>
# **restGetSearchableSystemsGitHubCode**
> List&lt;SearchableSystemMetaData&gt; restGetSearchableSystemsGitHubCode()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubCodeSearchServiceControllerApi;


GitHubCodeSearchServiceControllerApi apiInstance = new GitHubCodeSearchServiceControllerApi();
try {
    List<SearchableSystemMetaData> result = apiInstance.restGetSearchableSystemsGitHubCode();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubCodeSearchServiceControllerApi#restGetSearchableSystemsGitHubCode");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**List&lt;SearchableSystemMetaData&gt;**](SearchableSystemMetaData.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="restIsEnabledGitHubCode"></a>
# **restIsEnabledGitHubCode**
> Boolean restIsEnabledGitHubCode()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubCodeSearchServiceControllerApi;


GitHubCodeSearchServiceControllerApi apiInstance = new GitHubCodeSearchServiceControllerApi();
try {
    Boolean result = apiInstance.restIsEnabledGitHubCode();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubCodeSearchServiceControllerApi#restIsEnabledGitHubCode");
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
 - **Accept**: */*

<a name="restNativeSearchGitHubCode"></a>
# **restNativeSearchGitHubCode**
> List&lt;SearchResult&gt; restNativeSearchGitHubCode(body, systemId, nEntryLimit, connectTimeoutMillis, readTimeoutMillis, retries)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubCodeSearchServiceControllerApi;


GitHubCodeSearchServiceControllerApi apiInstance = new GitHubCodeSearchServiceControllerApi();
GitHubCodeSearchFilter body = new GitHubCodeSearchFilter(); // GitHubCodeSearchFilter | 
String systemId = "systemId_example"; // String | 
Integer nEntryLimit = 56; // Integer | 
Integer connectTimeoutMillis = 56; // Integer | 
Integer readTimeoutMillis = 56; // Integer | 
Integer retries = 56; // Integer | 
try {
    List<SearchResult> result = apiInstance.restNativeSearchGitHubCode(body, systemId, nEntryLimit, connectTimeoutMillis, readTimeoutMillis, retries);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubCodeSearchServiceControllerApi#restNativeSearchGitHubCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GitHubCodeSearchFilter**](GitHubCodeSearchFilter.md)|  |
 **systemId** | **String**|  |
 **nEntryLimit** | **Integer**|  |
 **connectTimeoutMillis** | **Integer**|  | [optional]
 **readTimeoutMillis** | **Integer**|  | [optional]
 **retries** | **Integer**|  | [optional]

### Return type

[**List&lt;SearchResult&gt;**](SearchResult.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restSearchGitHubCode"></a>
# **restSearchGitHubCode**
> List&lt;SearchResult&gt; restSearchGitHubCode(body, systemId, nEntryLimit, connectTimeoutMillis, readTimeoutMillis, retries)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubCodeSearchServiceControllerApi;


GitHubCodeSearchServiceControllerApi apiInstance = new GitHubCodeSearchServiceControllerApi();
SearchQuery body = new SearchQuery(); // SearchQuery | 
String systemId = "systemId_example"; // String | 
Integer nEntryLimit = 56; // Integer | 
Integer connectTimeoutMillis = 56; // Integer | 
Integer readTimeoutMillis = 56; // Integer | 
Integer retries = 56; // Integer | 
try {
    List<SearchResult> result = apiInstance.restSearchGitHubCode(body, systemId, nEntryLimit, connectTimeoutMillis, readTimeoutMillis, retries);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubCodeSearchServiceControllerApi#restSearchGitHubCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**SearchQuery**](SearchQuery.md)|  |
 **systemId** | **String**|  |
 **nEntryLimit** | **Integer**|  |
 **connectTimeoutMillis** | **Integer**|  | [optional]
 **readTimeoutMillis** | **Integer**|  | [optional]
 **retries** | **Integer**|  | [optional]

### Return type

[**List&lt;SearchResult&gt;**](SearchResult.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

