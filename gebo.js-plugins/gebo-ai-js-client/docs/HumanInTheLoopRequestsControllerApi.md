# GeboAiClient.HumanInTheLoopRequestsControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**answer**](HumanInTheLoopRequestsControllerApi.md#answer) | **POST** /api/users/HumanInTheLoopRequestsController/answer | 
[**humanInTheLoopRequest**](HumanInTheLoopRequestsControllerApi.md#humanInTheLoopRequest) | **GET** /api/users/HumanInTheLoopRequestsController/humanInTheLoopRequest | 

<a name="answer"></a>
# **answer**
> HumanInTheLoopAnswerAck answer(body, blockCode, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.HumanInTheLoopRequestsControllerApi();
let body = new GeboAiClient.NetworkOfAgentsSuspendedStateReaction(); // NetworkOfAgentsSuspendedStateReaction | 
let blockCode = "blockCode_example"; // String | 
let opts = { 
  'requestId': "requestId_example" // String | 
};
apiInstance.answer(body, blockCode, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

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
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.HumanInTheLoopRequestsControllerApi();
let blockCode = "blockCode_example"; // String | 

apiInstance.humanInTheLoopRequest(blockCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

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

