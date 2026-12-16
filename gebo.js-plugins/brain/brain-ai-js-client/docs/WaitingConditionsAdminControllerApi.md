# BrainClient.WaitingConditionsAdminControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**adminAbandon**](WaitingConditionsAdminControllerApi.md#adminAbandon) | **POST** /api/admin/WaitingConditionsAdminController/abandon | 
[**adminGoOnWithout**](WaitingConditionsAdminControllerApi.md#adminGoOnWithout) | **POST** /api/admin/WaitingConditionsAdminController/goOnWithout | 
[**allWaitingConditions**](WaitingConditionsAdminControllerApi.md#allWaitingConditions) | **GET** /api/admin/WaitingConditionsAdminController/allWaitingConditions | 

<a name="adminAbandon"></a>
# **adminAbandon**
> WaitingConditionsActionAck adminAbandon(blockCode)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.WaitingConditionsAdminControllerApi();
let blockCode = "blockCode_example"; // String | 

apiInstance.adminAbandon(blockCode).then((data) => {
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

[**WaitingConditionsActionAck**](WaitingConditionsActionAck.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="adminGoOnWithout"></a>
# **adminGoOnWithout**
> WaitingConditionsActionAck adminGoOnWithout(blockCode, opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.WaitingConditionsAdminControllerApi();
let blockCode = "blockCode_example"; // String | 
let opts = { 
  'body': ["body_example"] // [String] | 
};
apiInstance.adminGoOnWithout(blockCode, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **blockCode** | **String**|  | 
 **body** | [**[String]**](String.md)|  | [optional] 

### Return type

[**WaitingConditionsActionAck**](WaitingConditionsActionAck.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="allWaitingConditions"></a>
# **allWaitingConditions**
> [WaitingBlockView] allWaitingConditions(opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.WaitingConditionsAdminControllerApi();
let opts = { 
  'processRequests': false // Boolean | 
};
apiInstance.allWaitingConditions(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **processRequests** | **Boolean**|  | [optional] [default to false]

### Return type

[**[WaitingBlockView]**](WaitingBlockView.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

