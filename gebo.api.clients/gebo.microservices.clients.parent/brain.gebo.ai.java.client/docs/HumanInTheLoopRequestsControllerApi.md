# HumanInTheLoopRequestsControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**answer**](HumanInTheLoopRequestsControllerApi.md#answer) | **POST** /api/users/HumanInTheLoopRequestsController/answer | 
[**humanInTheLoopRequest**](HumanInTheLoopRequestsControllerApi.md#humanInTheLoopRequest) | **GET** /api/users/HumanInTheLoopRequestsController/humanInTheLoopRequest | 

<a name="answer"></a>
# **answer**
> HumanInTheLoopAnswerAck answer(body, blockCode, requestId)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.HumanInTheLoopRequestsControllerApi;


HumanInTheLoopRequestsControllerApi apiInstance = new HumanInTheLoopRequestsControllerApi();
NetworkOfAgentsSuspendedStateReaction body = new NetworkOfAgentsSuspendedStateReaction(); // NetworkOfAgentsSuspendedStateReaction | 
String blockCode = "blockCode_example"; // String | 
String requestId = "requestId_example"; // String | 
try {
    HumanInTheLoopAnswerAck result = apiInstance.answer(body, blockCode, requestId);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling HumanInTheLoopRequestsControllerApi#answer");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**NetworkOfAgentsSuspendedStateReaction**](NetworkOfAgentsSuspendedStateReaction.md)|  |
 **blockCode** | **String**|  |
 **requestId** | **String**|  | [optional]

### Return type

[**HumanInTheLoopAnswerAck**](HumanInTheLoopAnswerAck.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="humanInTheLoopRequest"></a>
# **humanInTheLoopRequest**
> HumanInTheLoopRequestView humanInTheLoopRequest(blockCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.HumanInTheLoopRequestsControllerApi;


HumanInTheLoopRequestsControllerApi apiInstance = new HumanInTheLoopRequestsControllerApi();
String blockCode = "blockCode_example"; // String | 
try {
    HumanInTheLoopRequestView result = apiInstance.humanInTheLoopRequest(blockCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling HumanInTheLoopRequestsControllerApi#humanInTheLoopRequest");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **blockCode** | **String**|  |

### Return type

[**HumanInTheLoopRequestView**](HumanInTheLoopRequestView.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

