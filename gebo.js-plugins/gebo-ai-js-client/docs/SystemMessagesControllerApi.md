# GeboAiClient.SystemMessagesControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**dismissSystemMessage**](SystemMessagesControllerApi.md#dismissSystemMessage) | **POST** /api/users/SystemMessagesController/dismissSystemMessage | 
[**getMySystemMessages**](SystemMessagesControllerApi.md#getMySystemMessages) | **GET** /api/users/SystemMessagesController/getMySystemMessages | 

<a name="dismissSystemMessage"></a>
# **dismissSystemMessage**
> OperationStatusBoolean dismissSystemMessage(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SystemMessagesControllerApi();
let body = new GeboAiClient.DismissSystemMessageRequest(); // DismissSystemMessageRequest | 

apiInstance.dismissSystemMessage(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**DismissSystemMessageRequest**](DismissSystemMessageRequest.md)|  | 

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="getMySystemMessages"></a>
# **getMySystemMessages**
> [GSystemMessage] getMySystemMessages()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SystemMessagesControllerApi();
apiInstance.getMySystemMessages().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GSystemMessage]**](GSystemMessage.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

