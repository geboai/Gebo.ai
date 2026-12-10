# DocumentsCacheServiceControllerApi

All URIs are relative to *http://localhost:13004/chunker*

Method | HTTP request | Description
------------- | ------------- | -------------
[**cacheDocument**](DocumentsCacheServiceControllerApi.md#cacheDocument) | **POST** /api/DocumentsCacheServiceController/cacheDocument | 
[**streamDocument**](DocumentsCacheServiceControllerApi.md#streamDocument) | **POST** /api/DocumentsCacheServiceController/streamDocument | 

<a name="cacheDocument"></a>
# **cacheDocument**
> CachedDocumentResponse cacheDocument(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.chunker.invoker.ApiException;
//import gebo.microservices.api.client.chunker.api.DocumentsCacheServiceControllerApi;


DocumentsCacheServiceControllerApi apiInstance = new DocumentsCacheServiceControllerApi();
StreamDocumentRequest body = new StreamDocumentRequest(); // StreamDocumentRequest | 
try {
    CachedDocumentResponse result = apiInstance.cacheDocument(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling DocumentsCacheServiceControllerApi#cacheDocument");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**StreamDocumentRequest**](StreamDocumentRequest.md)|  |

### Return type

[**CachedDocumentResponse**](CachedDocumentResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="streamDocument"></a>
# **streamDocument**
> File streamDocument(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.chunker.invoker.ApiException;
//import gebo.microservices.api.client.chunker.api.DocumentsCacheServiceControllerApi;


DocumentsCacheServiceControllerApi apiInstance = new DocumentsCacheServiceControllerApi();
StreamDocumentRequest body = new StreamDocumentRequest(); // StreamDocumentRequest | 
try {
    File result = apiInstance.streamDocument(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling DocumentsCacheServiceControllerApi#streamDocument");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**StreamDocumentRequest**](StreamDocumentRequest.md)|  |

### Return type

[**File**](File.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/octet-stream

