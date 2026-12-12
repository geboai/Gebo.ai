# GeboAiClient.ActionRequestsAdminControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**allDecidedActionRequests**](ActionRequestsAdminControllerApi.md#allDecidedActionRequests) | **GET** /api/admin/ActionRequestsAdminController/allDecidedActionRequests | 

<a name="allDecidedActionRequests"></a>
# **allDecidedActionRequests**
> [ActionRequestView] allDecidedActionRequests()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ActionRequestsAdminControllerApi();
apiInstance.allDecidedActionRequests().then((data) => {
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

