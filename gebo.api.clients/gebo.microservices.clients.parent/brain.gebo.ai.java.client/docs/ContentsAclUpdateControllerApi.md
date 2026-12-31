# ContentsAclUpdateControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**getContentsAclUpdateStatus**](ContentsAclUpdateControllerApi.md#getContentsAclUpdateStatus) | **POST** /api/admin/ContentsAclUpdateController/getContentsAclUpdateStatus | 
[**startContentsAclUpdate**](ContentsAclUpdateControllerApi.md#startContentsAclUpdate) | **POST** /api/admin/ContentsAclUpdateController/startContentsAclUpdate | 
[**stopContentsAclUpdate**](ContentsAclUpdateControllerApi.md#stopContentsAclUpdate) | **POST** /api/admin/ContentsAclUpdateController/stopContentsAclUpdate | 
[**streamContentsAclUpdateProgress**](ContentsAclUpdateControllerApi.md#streamContentsAclUpdateProgress) | **POST** /api/admin/ContentsAclUpdateController/streamContentsAclUpdateProgress | 

<a name="getContentsAclUpdateStatus"></a>
# **getContentsAclUpdateStatus**
> ContentsAclUpdateStatus getContentsAclUpdateStatus(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.ContentsAclUpdateControllerApi;


ContentsAclUpdateControllerApi apiInstance = new ContentsAclUpdateControllerApi();
GObjectRefGBaseObject body = new GObjectRefGBaseObject(); // GObjectRefGBaseObject | 
try {
    ContentsAclUpdateStatus result = apiInstance.getContentsAclUpdateStatus(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling ContentsAclUpdateControllerApi#getContentsAclUpdateStatus");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GObjectRefGBaseObject**](GObjectRefGBaseObject.md)|  |

### Return type

[**ContentsAclUpdateStatus**](ContentsAclUpdateStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="startContentsAclUpdate"></a>
# **startContentsAclUpdate**
> OperationStatusContentsAclUpdateProgress startContentsAclUpdate(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.ContentsAclUpdateControllerApi;


ContentsAclUpdateControllerApi apiInstance = new ContentsAclUpdateControllerApi();
GObjectRefGBaseObject body = new GObjectRefGBaseObject(); // GObjectRefGBaseObject | 
try {
    OperationStatusContentsAclUpdateProgress result = apiInstance.startContentsAclUpdate(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling ContentsAclUpdateControllerApi#startContentsAclUpdate");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GObjectRefGBaseObject**](GObjectRefGBaseObject.md)|  |

### Return type

[**OperationStatusContentsAclUpdateProgress**](OperationStatusContentsAclUpdateProgress.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="stopContentsAclUpdate"></a>
# **stopContentsAclUpdate**
> ContentsAclUpdateProgress stopContentsAclUpdate(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.ContentsAclUpdateControllerApi;


ContentsAclUpdateControllerApi apiInstance = new ContentsAclUpdateControllerApi();
ContentsAclUpdateJobParam body = new ContentsAclUpdateJobParam(); // ContentsAclUpdateJobParam | 
try {
    ContentsAclUpdateProgress result = apiInstance.stopContentsAclUpdate(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling ContentsAclUpdateControllerApi#stopContentsAclUpdate");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ContentsAclUpdateJobParam**](ContentsAclUpdateJobParam.md)|  |

### Return type

[**ContentsAclUpdateProgress**](ContentsAclUpdateProgress.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="streamContentsAclUpdateProgress"></a>
# **streamContentsAclUpdateProgress**
> List&lt;ServerSentEventContentsAclUpdateProgress&gt; streamContentsAclUpdateProgress(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.ContentsAclUpdateControllerApi;


ContentsAclUpdateControllerApi apiInstance = new ContentsAclUpdateControllerApi();
ContentsAclUpdateJobParam body = new ContentsAclUpdateJobParam(); // ContentsAclUpdateJobParam | 
try {
    List<ServerSentEventContentsAclUpdateProgress> result = apiInstance.streamContentsAclUpdateProgress(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling ContentsAclUpdateControllerApi#streamContentsAclUpdateProgress");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ContentsAclUpdateJobParam**](ContentsAclUpdateJobParam.md)|  |

### Return type

[**List&lt;ServerSentEventContentsAclUpdateProgress&gt;**](ServerSentEventContentsAclUpdateProgress.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: text/event-stream

