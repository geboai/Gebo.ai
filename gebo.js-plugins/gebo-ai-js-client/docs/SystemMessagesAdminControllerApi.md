# GeboAiClient.SystemMessagesAdminControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**getAllSystemMessages**](SystemMessagesAdminControllerApi.md#getAllSystemMessages) | **GET** /api/admin/SystemMessagesAdminController/getAllSystemMessages | 

<a name="getAllSystemMessages"></a>
# **getAllSystemMessages**
> [GSystemMessage] getAllSystemMessages()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SystemMessagesAdminControllerApi();
apiInstance.getAllSystemMessages().then((data) => {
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

