# BrainClient.ActionRequestsAdminControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**allDecidedActionRequests**](ActionRequestsAdminControllerApi.md#allDecidedActionRequests) | **GET** /api/admin/ActionRequestsAdminController/allDecidedActionRequests | 

<a name="allDecidedActionRequests"></a>
# **allDecidedActionRequests**
> [ActionRequestView] allDecidedActionRequests()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ActionRequestsAdminControllerApi();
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

