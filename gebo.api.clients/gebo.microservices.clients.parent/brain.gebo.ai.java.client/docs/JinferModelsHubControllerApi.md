# JinferModelsHubControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**describeJinferModel**](JinferModelsHubControllerApi.md#describeJinferModel) | **GET** /api/admin/JinferModelsHubController/describeJinferModel | 
[**describeJinferModelCompanions**](JinferModelsHubControllerApi.md#describeJinferModelCompanions) | **POST** /api/admin/JinferModelsHubController/describeJinferModelCompanions | 
[**getJinferCachedModels**](JinferModelsHubControllerApi.md#getJinferCachedModels) | **GET** /api/admin/JinferModelsHubController/getJinferCachedModels | 
[**getJinferCatalogModels**](JinferModelsHubControllerApi.md#getJinferCatalogModels) | **GET** /api/admin/JinferModelsHubController/getJinferCatalogModels | 
[**getJinferDownloadStatus**](JinferModelsHubControllerApi.md#getJinferDownloadStatus) | **GET** /api/admin/JinferModelsHubController/getJinferDownloadStatus | 
[**getJinferDownloads**](JinferModelsHubControllerApi.md#getJinferDownloads) | **GET** /api/admin/JinferModelsHubController/getJinferDownloads | 
[**getJinferRepositoryFiles**](JinferModelsHubControllerApi.md#getJinferRepositoryFiles) | **GET** /api/admin/JinferModelsHubController/getJinferRepositoryFiles | 
[**getJinferRuntimeInfo**](JinferModelsHubControllerApi.md#getJinferRuntimeInfo) | **GET** /api/admin/JinferModelsHubController/getJinferRuntimeInfo | 
[**removeJinferCachedModel**](JinferModelsHubControllerApi.md#removeJinferCachedModel) | **POST** /api/admin/JinferModelsHubController/removeJinferCachedModel | 
[**searchJinferHubModels**](JinferModelsHubControllerApi.md#searchJinferHubModels) | **GET** /api/admin/JinferModelsHubController/searchJinferHubModels | 
[**startJinferDownload**](JinferModelsHubControllerApi.md#startJinferDownload) | **POST** /api/admin/JinferModelsHubController/startJinferDownload | 

<a name="describeJinferModel"></a>
# **describeJinferModel**
> OperationStatusJinferRemoteModelInfo describeJinferModel(kind, ref, secretCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferModelsHubControllerApi;


JinferModelsHubControllerApi apiInstance = new JinferModelsHubControllerApi();
String kind = "kind_example"; // String | 
String ref = "ref_example"; // String | 
String secretCode = "secretCode_example"; // String | 
try {
    OperationStatusJinferRemoteModelInfo result = apiInstance.describeJinferModel(kind, ref, secretCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferModelsHubControllerApi#describeJinferModel");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **kind** | **String**|  | [enum: CHAT, EMBEDDING, RANKER, DECISION, TEXT_TO_SPEECH, TRANSCRIPT]
 **ref** | **String**|  |
 **secretCode** | **String**|  | [optional]

### Return type

[**OperationStatusJinferRemoteModelInfo**](OperationStatusJinferRemoteModelInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="describeJinferModelCompanions"></a>
# **describeJinferModelCompanions**
> OperationStatusListJinferModelCompanion describeJinferModelCompanions(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferModelsHubControllerApi;


JinferModelsHubControllerApi apiInstance = new JinferModelsHubControllerApi();
JinferDownloadRequest body = new JinferDownloadRequest(); // JinferDownloadRequest | 
try {
    OperationStatusListJinferModelCompanion result = apiInstance.describeJinferModelCompanions(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferModelsHubControllerApi#describeJinferModelCompanions");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**JinferDownloadRequest**](JinferDownloadRequest.md)|  |

### Return type

[**OperationStatusListJinferModelCompanion**](OperationStatusListJinferModelCompanion.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="getJinferCachedModels"></a>
# **getJinferCachedModels**
> List&lt;JinferCachedModel&gt; getJinferCachedModels(kind)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferModelsHubControllerApi;


JinferModelsHubControllerApi apiInstance = new JinferModelsHubControllerApi();
String kind = "kind_example"; // String | 
try {
    List<JinferCachedModel> result = apiInstance.getJinferCachedModels(kind);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferModelsHubControllerApi#getJinferCachedModels");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **kind** | **String**|  | [optional] [enum: CHAT, EMBEDDING, RANKER, DECISION, TEXT_TO_SPEECH, TRANSCRIPT]

### Return type

[**List&lt;JinferCachedModel&gt;**](JinferCachedModel.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferCatalogModels"></a>
# **getJinferCatalogModels**
> List&lt;JinferCatalogModel&gt; getJinferCatalogModels(kind)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferModelsHubControllerApi;


JinferModelsHubControllerApi apiInstance = new JinferModelsHubControllerApi();
String kind = "kind_example"; // String | 
try {
    List<JinferCatalogModel> result = apiInstance.getJinferCatalogModels(kind);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferModelsHubControllerApi#getJinferCatalogModels");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **kind** | **String**|  | [optional] [enum: CHAT, EMBEDDING, RANKER, DECISION, TEXT_TO_SPEECH, TRANSCRIPT]

### Return type

[**List&lt;JinferCatalogModel&gt;**](JinferCatalogModel.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferDownloadStatus"></a>
# **getJinferDownloadStatus**
> JinferDownloadStatus getJinferDownloadStatus(kind, ref)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferModelsHubControllerApi;


JinferModelsHubControllerApi apiInstance = new JinferModelsHubControllerApi();
String kind = "kind_example"; // String | 
String ref = "ref_example"; // String | 
try {
    JinferDownloadStatus result = apiInstance.getJinferDownloadStatus(kind, ref);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferModelsHubControllerApi#getJinferDownloadStatus");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **kind** | **String**|  | [enum: CHAT, EMBEDDING, RANKER, DECISION, TEXT_TO_SPEECH, TRANSCRIPT]
 **ref** | **String**|  |

### Return type

[**JinferDownloadStatus**](JinferDownloadStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferDownloads"></a>
# **getJinferDownloads**
> List&lt;JinferDownloadStatus&gt; getJinferDownloads()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferModelsHubControllerApi;


JinferModelsHubControllerApi apiInstance = new JinferModelsHubControllerApi();
try {
    List<JinferDownloadStatus> result = apiInstance.getJinferDownloads();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferModelsHubControllerApi#getJinferDownloads");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**List&lt;JinferDownloadStatus&gt;**](JinferDownloadStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferRepositoryFiles"></a>
# **getJinferRepositoryFiles**
> OperationStatusListJinferRemoteFile getJinferRepositoryFiles(kind, repository, secretCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferModelsHubControllerApi;


JinferModelsHubControllerApi apiInstance = new JinferModelsHubControllerApi();
String kind = "kind_example"; // String | 
String repository = "repository_example"; // String | 
String secretCode = "secretCode_example"; // String | 
try {
    OperationStatusListJinferRemoteFile result = apiInstance.getJinferRepositoryFiles(kind, repository, secretCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferModelsHubControllerApi#getJinferRepositoryFiles");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **kind** | **String**|  | [enum: CHAT, EMBEDDING, RANKER, DECISION, TEXT_TO_SPEECH, TRANSCRIPT]
 **repository** | **String**|  |
 **secretCode** | **String**|  | [optional]

### Return type

[**OperationStatusListJinferRemoteFile**](OperationStatusListJinferRemoteFile.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getJinferRuntimeInfo"></a>
# **getJinferRuntimeInfo**
> JinferRuntimeInfo getJinferRuntimeInfo()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferModelsHubControllerApi;


JinferModelsHubControllerApi apiInstance = new JinferModelsHubControllerApi();
try {
    JinferRuntimeInfo result = apiInstance.getJinferRuntimeInfo();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferModelsHubControllerApi#getJinferRuntimeInfo");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**JinferRuntimeInfo**](JinferRuntimeInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="removeJinferCachedModel"></a>
# **removeJinferCachedModel**
> OperationStatusBoolean removeJinferCachedModel(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferModelsHubControllerApi;


JinferModelsHubControllerApi apiInstance = new JinferModelsHubControllerApi();
JinferDownloadRequest body = new JinferDownloadRequest(); // JinferDownloadRequest | 
try {
    OperationStatusBoolean result = apiInstance.removeJinferCachedModel(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferModelsHubControllerApi#removeJinferCachedModel");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**JinferDownloadRequest**](JinferDownloadRequest.md)|  |

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="searchJinferHubModels"></a>
# **searchJinferHubModels**
> OperationStatusJinferHubSearchPage searchJinferHubModels(kind, filter, page, secretCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferModelsHubControllerApi;


JinferModelsHubControllerApi apiInstance = new JinferModelsHubControllerApi();
String kind = "kind_example"; // String | 
String filter = "filter_example"; // String | 
Integer page = 0; // Integer | 
String secretCode = "secretCode_example"; // String | 
try {
    OperationStatusJinferHubSearchPage result = apiInstance.searchJinferHubModels(kind, filter, page, secretCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferModelsHubControllerApi#searchJinferHubModels");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **kind** | **String**|  | [enum: CHAT, EMBEDDING, RANKER, DECISION, TEXT_TO_SPEECH, TRANSCRIPT]
 **filter** | **String**|  | [optional]
 **page** | **Integer**|  | [optional] [default to 0]
 **secretCode** | **String**|  | [optional]

### Return type

[**OperationStatusJinferHubSearchPage**](OperationStatusJinferHubSearchPage.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="startJinferDownload"></a>
# **startJinferDownload**
> OperationStatusJinferDownloadStatus startJinferDownload(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.JinferModelsHubControllerApi;


JinferModelsHubControllerApi apiInstance = new JinferModelsHubControllerApi();
JinferDownloadRequest body = new JinferDownloadRequest(); // JinferDownloadRequest | 
try {
    OperationStatusJinferDownloadStatus result = apiInstance.startJinferDownload(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling JinferModelsHubControllerApi#startJinferDownload");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**JinferDownloadRequest**](JinferDownloadRequest.md)|  |

### Return type

[**OperationStatusJinferDownloadStatus**](OperationStatusJinferDownloadStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

