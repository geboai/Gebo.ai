# ActionRequestsAdminControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**allDecidedActionRequests**](ActionRequestsAdminControllerApi.md#allDecidedActionRequests) | **GET** /api/admin/ActionRequestsAdminController/allDecidedActionRequests | 

<a name="allDecidedActionRequests"></a>
# **allDecidedActionRequests**
> List&lt;ActionRequestView&gt; allDecidedActionRequests()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.ActionRequestsAdminControllerApi;


ActionRequestsAdminControllerApi apiInstance = new ActionRequestsAdminControllerApi();
try {
    List<ActionRequestView> result = apiInstance.allDecidedActionRequests();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling ActionRequestsAdminControllerApi#allDecidedActionRequests");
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

