# GitHubIssuesSearchServiceControllerApi

All URIs are relative to *http://localhost:13025/github*

Method | HTTP request | Description
------------- | ------------- | -------------
[**restAggregateGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restAggregateGitHubIssues) | **POST** /api/users/GitHubIssuesSearchServiceController/aggregate | 
[**restCreateCustomTemplateParamsMapGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restCreateCustomTemplateParamsMapGitHubIssues) | **POST** /api/users/GitHubIssuesSearchServiceController/createCustomTemplateParamsMap | 
[**restExtractRelatedAnalisysReferencesGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restExtractRelatedAnalisysReferencesGitHubIssues) | **POST** /api/users/GitHubIssuesSearchServiceController/extractRelatedAnalisysReferences | 
[**restFindSystemByIdGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restFindSystemByIdGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/findSystemById | 
[**restFindSystemBySearchResultGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restFindSystemBySearchResultGitHubIssues) | **POST** /api/users/GitHubIssuesSearchServiceController/findSystemBySearchResult | 
[**restGetCachedCataloguesGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetCachedCataloguesGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getCachedCatalogues | 
[**restGetCataloguesListSampleGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetCataloguesListSampleGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getCataloguesListSample | 
[**restGetDescriptionGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetDescriptionGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getDescription | 
[**restGetIdGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetIdGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getId | 
[**restGetMessagingModuleIdGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetMessagingModuleIdGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getMessagingModuleId | 
[**restGetNativePromptTemplateUseCodeGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetNativePromptTemplateUseCodeGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getNativePromptTemplateUseCode | 
[**restGetProductIdGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetProductIdGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getProductId | 
[**restGetQueriesGenerationPromptUseCodeGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetQueriesGenerationPromptUseCodeGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getQueriesGenerationPromptUseCode | 
[**restGetSearchableSystemsGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetSearchableSystemsGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getSearchableSystems | 
[**restIsEnabledGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restIsEnabledGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/isEnabled | 
[**restNativeSearchGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restNativeSearchGitHubIssues) | **POST** /api/users/GitHubIssuesSearchServiceController/nativeSearch | 
[**restSearchGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restSearchGitHubIssues) | **POST** /api/users/GitHubIssuesSearchServiceController/search | 

<a name="restAggregateGitHubIssues"></a>
# **restAggregateGitHubIssues**
> GitHubResultsExtractionData restAggregateGitHubIssues(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubIssuesSearchServiceControllerApi;


GitHubIssuesSearchServiceControllerApi apiInstance = new GitHubIssuesSearchServiceControllerApi();
AggregateRequestBodyGitHubResultsExtractionData body = new AggregateRequestBodyGitHubResultsExtractionData(); // AggregateRequestBodyGitHubResultsExtractionData | 
try {
    GitHubResultsExtractionData result = apiInstance.restAggregateGitHubIssues(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubIssuesSearchServiceControllerApi#restAggregateGitHubIssues");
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

<a name="restCreateCustomTemplateParamsMapGitHubIssues"></a>
# **restCreateCustomTemplateParamsMapGitHubIssues**
> Map&lt;String, Object&gt; restCreateCustomTemplateParamsMapGitHubIssues(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubIssuesSearchServiceControllerApi;


GitHubIssuesSearchServiceControllerApi apiInstance = new GitHubIssuesSearchServiceControllerApi();
CustomTemplateParamsRequestBody body = new CustomTemplateParamsRequestBody(); // CustomTemplateParamsRequestBody | 
try {
    Map<String, Object> result = apiInstance.restCreateCustomTemplateParamsMapGitHubIssues(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubIssuesSearchServiceControllerApi#restCreateCustomTemplateParamsMapGitHubIssues");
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

<a name="restExtractRelatedAnalisysReferencesGitHubIssues"></a>
# **restExtractRelatedAnalisysReferencesGitHubIssues**
> SearchResultAnalisysOutcome restExtractRelatedAnalisysReferencesGitHubIssues(body, systemId)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubIssuesSearchServiceControllerApi;


GitHubIssuesSearchServiceControllerApi apiInstance = new GitHubIssuesSearchServiceControllerApi();
GitHubResultsExtractionData body = new GitHubResultsExtractionData(); // GitHubResultsExtractionData | 
String systemId = "systemId_example"; // String | 
try {
    SearchResultAnalisysOutcome result = apiInstance.restExtractRelatedAnalisysReferencesGitHubIssues(body, systemId);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubIssuesSearchServiceControllerApi#restExtractRelatedAnalisysReferencesGitHubIssues");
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

<a name="restFindSystemByIdGitHubIssues"></a>
# **restFindSystemByIdGitHubIssues**
> SearchableSystemMetaData restFindSystemByIdGitHubIssues(systemId)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubIssuesSearchServiceControllerApi;


GitHubIssuesSearchServiceControllerApi apiInstance = new GitHubIssuesSearchServiceControllerApi();
String systemId = "systemId_example"; // String | 
try {
    SearchableSystemMetaData result = apiInstance.restFindSystemByIdGitHubIssues(systemId);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubIssuesSearchServiceControllerApi#restFindSystemByIdGitHubIssues");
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

<a name="restFindSystemBySearchResultGitHubIssues"></a>
# **restFindSystemBySearchResultGitHubIssues**
> SearchableSystemMetaData restFindSystemBySearchResultGitHubIssues(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubIssuesSearchServiceControllerApi;


GitHubIssuesSearchServiceControllerApi apiInstance = new GitHubIssuesSearchServiceControllerApi();
SearchResult body = new SearchResult(); // SearchResult | 
try {
    SearchableSystemMetaData result = apiInstance.restFindSystemBySearchResultGitHubIssues(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubIssuesSearchServiceControllerApi#restFindSystemBySearchResultGitHubIssues");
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

<a name="restGetCachedCataloguesGitHubIssues"></a>
# **restGetCachedCataloguesGitHubIssues**
> List&lt;CatalogueSample&gt; restGetCachedCataloguesGitHubIssues(systemConfigurationCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubIssuesSearchServiceControllerApi;


GitHubIssuesSearchServiceControllerApi apiInstance = new GitHubIssuesSearchServiceControllerApi();
String systemConfigurationCode = "systemConfigurationCode_example"; // String | 
try {
    List<CatalogueSample> result = apiInstance.restGetCachedCataloguesGitHubIssues(systemConfigurationCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubIssuesSearchServiceControllerApi#restGetCachedCataloguesGitHubIssues");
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

<a name="restGetCataloguesListSampleGitHubIssues"></a>
# **restGetCataloguesListSampleGitHubIssues**
> List&lt;CatalogueSample&gt; restGetCataloguesListSampleGitHubIssues(configurationCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubIssuesSearchServiceControllerApi;


GitHubIssuesSearchServiceControllerApi apiInstance = new GitHubIssuesSearchServiceControllerApi();
String configurationCode = "configurationCode_example"; // String | 
try {
    List<CatalogueSample> result = apiInstance.restGetCataloguesListSampleGitHubIssues(configurationCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubIssuesSearchServiceControllerApi#restGetCataloguesListSampleGitHubIssues");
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

<a name="restGetDescriptionGitHubIssues"></a>
# **restGetDescriptionGitHubIssues**
> String restGetDescriptionGitHubIssues()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubIssuesSearchServiceControllerApi;


GitHubIssuesSearchServiceControllerApi apiInstance = new GitHubIssuesSearchServiceControllerApi();
try {
    String result = apiInstance.restGetDescriptionGitHubIssues();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubIssuesSearchServiceControllerApi#restGetDescriptionGitHubIssues");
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

<a name="restGetIdGitHubIssues"></a>
# **restGetIdGitHubIssues**
> String restGetIdGitHubIssues()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubIssuesSearchServiceControllerApi;


GitHubIssuesSearchServiceControllerApi apiInstance = new GitHubIssuesSearchServiceControllerApi();
try {
    String result = apiInstance.restGetIdGitHubIssues();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubIssuesSearchServiceControllerApi#restGetIdGitHubIssues");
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

<a name="restGetMessagingModuleIdGitHubIssues"></a>
# **restGetMessagingModuleIdGitHubIssues**
> String restGetMessagingModuleIdGitHubIssues()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubIssuesSearchServiceControllerApi;


GitHubIssuesSearchServiceControllerApi apiInstance = new GitHubIssuesSearchServiceControllerApi();
try {
    String result = apiInstance.restGetMessagingModuleIdGitHubIssues();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubIssuesSearchServiceControllerApi#restGetMessagingModuleIdGitHubIssues");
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

<a name="restGetNativePromptTemplateUseCodeGitHubIssues"></a>
# **restGetNativePromptTemplateUseCodeGitHubIssues**
> String restGetNativePromptTemplateUseCodeGitHubIssues()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubIssuesSearchServiceControllerApi;


GitHubIssuesSearchServiceControllerApi apiInstance = new GitHubIssuesSearchServiceControllerApi();
try {
    String result = apiInstance.restGetNativePromptTemplateUseCodeGitHubIssues();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubIssuesSearchServiceControllerApi#restGetNativePromptTemplateUseCodeGitHubIssues");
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

<a name="restGetProductIdGitHubIssues"></a>
# **restGetProductIdGitHubIssues**
> String restGetProductIdGitHubIssues()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubIssuesSearchServiceControllerApi;


GitHubIssuesSearchServiceControllerApi apiInstance = new GitHubIssuesSearchServiceControllerApi();
try {
    String result = apiInstance.restGetProductIdGitHubIssues();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubIssuesSearchServiceControllerApi#restGetProductIdGitHubIssues");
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

<a name="restGetQueriesGenerationPromptUseCodeGitHubIssues"></a>
# **restGetQueriesGenerationPromptUseCodeGitHubIssues**
> String restGetQueriesGenerationPromptUseCodeGitHubIssues()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubIssuesSearchServiceControllerApi;


GitHubIssuesSearchServiceControllerApi apiInstance = new GitHubIssuesSearchServiceControllerApi();
try {
    String result = apiInstance.restGetQueriesGenerationPromptUseCodeGitHubIssues();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubIssuesSearchServiceControllerApi#restGetQueriesGenerationPromptUseCodeGitHubIssues");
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

<a name="restGetSearchableSystemsGitHubIssues"></a>
# **restGetSearchableSystemsGitHubIssues**
> List&lt;SearchableSystemMetaData&gt; restGetSearchableSystemsGitHubIssues()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubIssuesSearchServiceControllerApi;


GitHubIssuesSearchServiceControllerApi apiInstance = new GitHubIssuesSearchServiceControllerApi();
try {
    List<SearchableSystemMetaData> result = apiInstance.restGetSearchableSystemsGitHubIssues();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubIssuesSearchServiceControllerApi#restGetSearchableSystemsGitHubIssues");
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

<a name="restIsEnabledGitHubIssues"></a>
# **restIsEnabledGitHubIssues**
> Boolean restIsEnabledGitHubIssues()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubIssuesSearchServiceControllerApi;


GitHubIssuesSearchServiceControllerApi apiInstance = new GitHubIssuesSearchServiceControllerApi();
try {
    Boolean result = apiInstance.restIsEnabledGitHubIssues();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubIssuesSearchServiceControllerApi#restIsEnabledGitHubIssues");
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

<a name="restNativeSearchGitHubIssues"></a>
# **restNativeSearchGitHubIssues**
> List&lt;SearchResult&gt; restNativeSearchGitHubIssues(body, systemId, nEntryLimit, connectTimeoutMillis, readTimeoutMillis, retries)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubIssuesSearchServiceControllerApi;


GitHubIssuesSearchServiceControllerApi apiInstance = new GitHubIssuesSearchServiceControllerApi();
GitHubIssuesSearchFilter body = new GitHubIssuesSearchFilter(); // GitHubIssuesSearchFilter | 
String systemId = "systemId_example"; // String | 
Integer nEntryLimit = 56; // Integer | 
Integer connectTimeoutMillis = 56; // Integer | 
Integer readTimeoutMillis = 56; // Integer | 
Integer retries = 56; // Integer | 
try {
    List<SearchResult> result = apiInstance.restNativeSearchGitHubIssues(body, systemId, nEntryLimit, connectTimeoutMillis, readTimeoutMillis, retries);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubIssuesSearchServiceControllerApi#restNativeSearchGitHubIssues");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GitHubIssuesSearchFilter**](GitHubIssuesSearchFilter.md)|  |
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

<a name="restSearchGitHubIssues"></a>
# **restSearchGitHubIssues**
> List&lt;SearchResult&gt; restSearchGitHubIssues(body, systemId, nEntryLimit, connectTimeoutMillis, readTimeoutMillis, retries)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubIssuesSearchServiceControllerApi;


GitHubIssuesSearchServiceControllerApi apiInstance = new GitHubIssuesSearchServiceControllerApi();
SearchQuery body = new SearchQuery(); // SearchQuery | 
String systemId = "systemId_example"; // String | 
Integer nEntryLimit = 56; // Integer | 
Integer connectTimeoutMillis = 56; // Integer | 
Integer readTimeoutMillis = 56; // Integer | 
Integer retries = 56; // Integer | 
try {
    List<SearchResult> result = apiInstance.restSearchGitHubIssues(body, systemId, nEntryLimit, connectTimeoutMillis, readTimeoutMillis, retries);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubIssuesSearchServiceControllerApi#restSearchGitHubIssues");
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

