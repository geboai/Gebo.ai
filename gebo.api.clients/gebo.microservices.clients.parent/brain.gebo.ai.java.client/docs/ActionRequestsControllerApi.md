# ActionRequestsControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**conversationActionRequests**](ActionRequestsControllerApi.md#conversationActionRequests) | **GET** /api/users/ActionRequestsController/conversationActionRequests | 
[**decidedActionRequests**](ActionRequestsControllerApi.md#decidedActionRequests) | **GET** /api/users/ActionRequestsController/decidedActionRequests | 

<a name="conversationActionRequests"></a>
# **conversationActionRequests**
> List&lt;ActionRequestView&gt; conversationActionRequests(conversationCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.ActionRequestsControllerApi;


ActionRequestsControllerApi apiInstance = new ActionRequestsControllerApi();
String conversationCode = "conversationCode_example"; // String | 
try {
    List<ActionRequestView> result = apiInstance.conversationActionRequests(conversationCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling ActionRequestsControllerApi#conversationActionRequests");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **conversationCode** | **String**|  |

### Return type

[**List&lt;ActionRequestView&gt;**](ActionRequestView.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="decidedActionRequests"></a>
# **decidedActionRequests**
> List&lt;ActionRequestView&gt; decidedActionRequests()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.ActionRequestsControllerApi;


ActionRequestsControllerApi apiInstance = new ActionRequestsControllerApi();
try {
    List<ActionRequestView> result = apiInstance.decidedActionRequests();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling ActionRequestsControllerApi#decidedActionRequests");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**List&lt;ActionRequestView&gt;**](ActionRequestView.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

