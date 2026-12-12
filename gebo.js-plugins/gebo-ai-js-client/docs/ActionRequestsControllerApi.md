# GeboAiClient.ActionRequestsControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**conversationActionRequests**](ActionRequestsControllerApi.md#conversationActionRequests) | **GET** /api/users/ActionRequestsController/conversationActionRequests | 
[**decidedActionRequests**](ActionRequestsControllerApi.md#decidedActionRequests) | **GET** /api/users/ActionRequestsController/decidedActionRequests | 

<a name="conversationActionRequests"></a>
# **conversationActionRequests**
> [ActionRequestView] conversationActionRequests(conversationCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ActionRequestsControllerApi();
let conversationCode = "conversationCode_example"; // String | 

apiInstance.conversationActionRequests(conversationCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **conversationCode** | **String**|  | 

### Return type

[**[ActionRequestView]**](ActionRequestView.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="decidedActionRequests"></a>
# **decidedActionRequests**
> [ActionRequestView] decidedActionRequests()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ActionRequestsControllerApi();
apiInstance.decidedActionRequests().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[ActionRequestView]**](ActionRequestView.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

