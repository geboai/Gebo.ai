# GitHubDiscussionsSearchServiceControllerApi

All URIs are relative to *http://localhost:13025/github*

Method | HTTP request | Description
------------- | ------------- | -------------
[**restAggregateGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restAggregateGitHubDiscussions) | **POST** /api/users/GitHubDiscussionsSearchServiceController/aggregate | 
[**restCreateCustomTemplateParamsMapGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restCreateCustomTemplateParamsMapGitHubDiscussions) | **POST** /api/users/GitHubDiscussionsSearchServiceController/createCustomTemplateParamsMap | 
[**restExtractRelatedAnalisysReferencesGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restExtractRelatedAnalisysReferencesGitHubDiscussions) | **POST** /api/users/GitHubDiscussionsSearchServiceController/extractRelatedAnalisysReferences | 
[**restFindSystemByIdGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restFindSystemByIdGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/findSystemById | 
[**restFindSystemBySearchResultGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restFindSystemBySearchResultGitHubDiscussions) | **POST** /api/users/GitHubDiscussionsSearchServiceController/findSystemBySearchResult | 
[**restGetCachedCataloguesGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetCachedCataloguesGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getCachedCatalogues | 
[**restGetCataloguesListSampleGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetCataloguesListSampleGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getCataloguesListSample | 
[**restGetDescriptionGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetDescriptionGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getDescription | 
[**restGetIdGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetIdGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getId | 
[**restGetMessagingModuleIdGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetMessagingModuleIdGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getMessagingModuleId | 
[**restGetNativePromptTemplateUseCodeGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetNativePromptTemplateUseCodeGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getNativePromptTemplateUseCode | 
[**restGetProductIdGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetProductIdGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getProductId | 
[**restGetQueriesGenerationPromptUseCodeGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetQueriesGenerationPromptUseCodeGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getQueriesGenerationPromptUseCode | 
[**restGetSearchableSystemsGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetSearchableSystemsGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getSearchableSystems | 
[**restIsEnabledGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restIsEnabledGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/isEnabled | 
[**restNativeSearchGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restNativeSearchGitHubDiscussions) | **POST** /api/users/GitHubDiscussionsSearchServiceController/nativeSearch | 
[**restSearchGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restSearchGitHubDiscussions) | **POST** /api/users/GitHubDiscussionsSearchServiceController/search | 

<a name="restAggregateGitHubDiscussions"></a>
# **restAggregateGitHubDiscussions**
> GitHubResultsExtractionData restAggregateGitHubDiscussions(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubDiscussionsSearchServiceControllerApi;


GitHubDiscussionsSearchServiceControllerApi apiInstance = new GitHubDiscussionsSearchServiceControllerApi();
AggregateRequestBodyGitHubResultsExtractionData body = new AggregateRequestBodyGitHubResultsExtractionData(); // AggregateRequestBodyGitHubResultsExtractionData | 
try {
    GitHubResultsExtractionData result = apiInstance.restAggregateGitHubDiscussions(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubDiscussionsSearchServiceControllerApi#restAggregateGitHubDiscussions");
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

<a name="restCreateCustomTemplateParamsMapGitHubDiscussions"></a>
# **restCreateCustomTemplateParamsMapGitHubDiscussions**
> Map&lt;String, Object&gt; restCreateCustomTemplateParamsMapGitHubDiscussions(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubDiscussionsSearchServiceControllerApi;


GitHubDiscussionsSearchServiceControllerApi apiInstance = new GitHubDiscussionsSearchServiceControllerApi();
CustomTemplateParamsRequestBody body = new CustomTemplateParamsRequestBody(); // CustomTemplateParamsRequestBody | 
try {
    Map<String, Object> result = apiInstance.restCreateCustomTemplateParamsMapGitHubDiscussions(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubDiscussionsSearchServiceControllerApi#restCreateCustomTemplateParamsMapGitHubDiscussions");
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

<a name="restExtractRelatedAnalisysReferencesGitHubDiscussions"></a>
# **restExtractRelatedAnalisysReferencesGitHubDiscussions**
> SearchResultAnalisysOutcome restExtractRelatedAnalisysReferencesGitHubDiscussions(body, systemId)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubDiscussionsSearchServiceControllerApi;


GitHubDiscussionsSearchServiceControllerApi apiInstance = new GitHubDiscussionsSearchServiceControllerApi();
GitHubResultsExtractionData body = new GitHubResultsExtractionData(); // GitHubResultsExtractionData | 
String systemId = "systemId_example"; // String | 
try {
    SearchResultAnalisysOutcome result = apiInstance.restExtractRelatedAnalisysReferencesGitHubDiscussions(body, systemId);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubDiscussionsSearchServiceControllerApi#restExtractRelatedAnalisysReferencesGitHubDiscussions");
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

<a name="restFindSystemByIdGitHubDiscussions"></a>
# **restFindSystemByIdGitHubDiscussions**
> SearchableSystemMetaData restFindSystemByIdGitHubDiscussions(systemId)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubDiscussionsSearchServiceControllerApi;


GitHubDiscussionsSearchServiceControllerApi apiInstance = new GitHubDiscussionsSearchServiceControllerApi();
String systemId = "systemId_example"; // String | 
try {
    SearchableSystemMetaData result = apiInstance.restFindSystemByIdGitHubDiscussions(systemId);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubDiscussionsSearchServiceControllerApi#restFindSystemByIdGitHubDiscussions");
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

<a name="restFindSystemBySearchResultGitHubDiscussions"></a>
# **restFindSystemBySearchResultGitHubDiscussions**
> SearchableSystemMetaData restFindSystemBySearchResultGitHubDiscussions(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubDiscussionsSearchServiceControllerApi;


GitHubDiscussionsSearchServiceControllerApi apiInstance = new GitHubDiscussionsSearchServiceControllerApi();
SearchResult body = new SearchResult(); // SearchResult | 
try {
    SearchableSystemMetaData result = apiInstance.restFindSystemBySearchResultGitHubDiscussions(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubDiscussionsSearchServiceControllerApi#restFindSystemBySearchResultGitHubDiscussions");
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

<a name="restGetCachedCataloguesGitHubDiscussions"></a>
# **restGetCachedCataloguesGitHubDiscussions**
> List&lt;CatalogueSample&gt; restGetCachedCataloguesGitHubDiscussions(systemConfigurationCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubDiscussionsSearchServiceControllerApi;


GitHubDiscussionsSearchServiceControllerApi apiInstance = new GitHubDiscussionsSearchServiceControllerApi();
String systemConfigurationCode = "systemConfigurationCode_example"; // String | 
try {
    List<CatalogueSample> result = apiInstance.restGetCachedCataloguesGitHubDiscussions(systemConfigurationCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubDiscussionsSearchServiceControllerApi#restGetCachedCataloguesGitHubDiscussions");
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

<a name="restGetCataloguesListSampleGitHubDiscussions"></a>
# **restGetCataloguesListSampleGitHubDiscussions**
> List&lt;CatalogueSample&gt; restGetCataloguesListSampleGitHubDiscussions(configurationCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubDiscussionsSearchServiceControllerApi;


GitHubDiscussionsSearchServiceControllerApi apiInstance = new GitHubDiscussionsSearchServiceControllerApi();
String configurationCode = "configurationCode_example"; // String | 
try {
    List<CatalogueSample> result = apiInstance.restGetCataloguesListSampleGitHubDiscussions(configurationCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubDiscussionsSearchServiceControllerApi#restGetCataloguesListSampleGitHubDiscussions");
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

<a name="restGetDescriptionGitHubDiscussions"></a>
# **restGetDescriptionGitHubDiscussions**
> String restGetDescriptionGitHubDiscussions()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubDiscussionsSearchServiceControllerApi;


GitHubDiscussionsSearchServiceControllerApi apiInstance = new GitHubDiscussionsSearchServiceControllerApi();
try {
    String result = apiInstance.restGetDescriptionGitHubDiscussions();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubDiscussionsSearchServiceControllerApi#restGetDescriptionGitHubDiscussions");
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

<a name="restGetIdGitHubDiscussions"></a>
# **restGetIdGitHubDiscussions**
> String restGetIdGitHubDiscussions()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubDiscussionsSearchServiceControllerApi;


GitHubDiscussionsSearchServiceControllerApi apiInstance = new GitHubDiscussionsSearchServiceControllerApi();
try {
    String result = apiInstance.restGetIdGitHubDiscussions();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubDiscussionsSearchServiceControllerApi#restGetIdGitHubDiscussions");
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

<a name="restGetMessagingModuleIdGitHubDiscussions"></a>
# **restGetMessagingModuleIdGitHubDiscussions**
> String restGetMessagingModuleIdGitHubDiscussions()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubDiscussionsSearchServiceControllerApi;


GitHubDiscussionsSearchServiceControllerApi apiInstance = new GitHubDiscussionsSearchServiceControllerApi();
try {
    String result = apiInstance.restGetMessagingModuleIdGitHubDiscussions();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubDiscussionsSearchServiceControllerApi#restGetMessagingModuleIdGitHubDiscussions");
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

<a name="restGetNativePromptTemplateUseCodeGitHubDiscussions"></a>
# **restGetNativePromptTemplateUseCodeGitHubDiscussions**
> String restGetNativePromptTemplateUseCodeGitHubDiscussions()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubDiscussionsSearchServiceControllerApi;


GitHubDiscussionsSearchServiceControllerApi apiInstance = new GitHubDiscussionsSearchServiceControllerApi();
try {
    String result = apiInstance.restGetNativePromptTemplateUseCodeGitHubDiscussions();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubDiscussionsSearchServiceControllerApi#restGetNativePromptTemplateUseCodeGitHubDiscussions");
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

<a name="restGetProductIdGitHubDiscussions"></a>
# **restGetProductIdGitHubDiscussions**
> String restGetProductIdGitHubDiscussions()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubDiscussionsSearchServiceControllerApi;


GitHubDiscussionsSearchServiceControllerApi apiInstance = new GitHubDiscussionsSearchServiceControllerApi();
try {
    String result = apiInstance.restGetProductIdGitHubDiscussions();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubDiscussionsSearchServiceControllerApi#restGetProductIdGitHubDiscussions");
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

<a name="restGetQueriesGenerationPromptUseCodeGitHubDiscussions"></a>
# **restGetQueriesGenerationPromptUseCodeGitHubDiscussions**
> String restGetQueriesGenerationPromptUseCodeGitHubDiscussions()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubDiscussionsSearchServiceControllerApi;


GitHubDiscussionsSearchServiceControllerApi apiInstance = new GitHubDiscussionsSearchServiceControllerApi();
try {
    String result = apiInstance.restGetQueriesGenerationPromptUseCodeGitHubDiscussions();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubDiscussionsSearchServiceControllerApi#restGetQueriesGenerationPromptUseCodeGitHubDiscussions");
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

<a name="restGetSearchableSystemsGitHubDiscussions"></a>
# **restGetSearchableSystemsGitHubDiscussions**
> List&lt;SearchableSystemMetaData&gt; restGetSearchableSystemsGitHubDiscussions()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubDiscussionsSearchServiceControllerApi;


GitHubDiscussionsSearchServiceControllerApi apiInstance = new GitHubDiscussionsSearchServiceControllerApi();
try {
    List<SearchableSystemMetaData> result = apiInstance.restGetSearchableSystemsGitHubDiscussions();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubDiscussionsSearchServiceControllerApi#restGetSearchableSystemsGitHubDiscussions");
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

<a name="restIsEnabledGitHubDiscussions"></a>
# **restIsEnabledGitHubDiscussions**
> Boolean restIsEnabledGitHubDiscussions()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubDiscussionsSearchServiceControllerApi;


GitHubDiscussionsSearchServiceControllerApi apiInstance = new GitHubDiscussionsSearchServiceControllerApi();
try {
    Boolean result = apiInstance.restIsEnabledGitHubDiscussions();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubDiscussionsSearchServiceControllerApi#restIsEnabledGitHubDiscussions");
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

<a name="restNativeSearchGitHubDiscussions"></a>
# **restNativeSearchGitHubDiscussions**
> List&lt;SearchResult&gt; restNativeSearchGitHubDiscussions(body, systemId, nEntryLimit, connectTimeoutMillis, readTimeoutMillis, retries)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubDiscussionsSearchServiceControllerApi;


GitHubDiscussionsSearchServiceControllerApi apiInstance = new GitHubDiscussionsSearchServiceControllerApi();
GitHubDiscussionsSearchFilter body = new GitHubDiscussionsSearchFilter(); // GitHubDiscussionsSearchFilter | 
String systemId = "systemId_example"; // String | 
Integer nEntryLimit = 56; // Integer | 
Integer connectTimeoutMillis = 56; // Integer | 
Integer readTimeoutMillis = 56; // Integer | 
Integer retries = 56; // Integer | 
try {
    List<SearchResult> result = apiInstance.restNativeSearchGitHubDiscussions(body, systemId, nEntryLimit, connectTimeoutMillis, readTimeoutMillis, retries);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubDiscussionsSearchServiceControllerApi#restNativeSearchGitHubDiscussions");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GitHubDiscussionsSearchFilter**](GitHubDiscussionsSearchFilter.md)|  |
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

<a name="restSearchGitHubDiscussions"></a>
# **restSearchGitHubDiscussions**
> List&lt;SearchResult&gt; restSearchGitHubDiscussions(body, systemId, nEntryLimit, connectTimeoutMillis, readTimeoutMillis, retries)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubDiscussionsSearchServiceControllerApi;


GitHubDiscussionsSearchServiceControllerApi apiInstance = new GitHubDiscussionsSearchServiceControllerApi();
SearchQuery body = new SearchQuery(); // SearchQuery | 
String systemId = "systemId_example"; // String | 
Integer nEntryLimit = 56; // Integer | 
Integer connectTimeoutMillis = 56; // Integer | 
Integer readTimeoutMillis = 56; // Integer | 
Integer retries = 56; // Integer | 
try {
    List<SearchResult> result = apiInstance.restSearchGitHubDiscussions(body, systemId, nEntryLimit, connectTimeoutMillis, readTimeoutMillis, retries);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubDiscussionsSearchServiceControllerApi#restSearchGitHubDiscussions");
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

