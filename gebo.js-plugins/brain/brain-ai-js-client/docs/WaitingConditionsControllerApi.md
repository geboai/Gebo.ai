# BrainClient.WaitingConditionsControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**abandon**](WaitingConditionsControllerApi.md#abandon) | **POST** /api/users/WaitingConditionsController/abandon | 
[**goOnWithout**](WaitingConditionsControllerApi.md#goOnWithout) | **POST** /api/users/WaitingConditionsController/goOnWithout | 
[**waitingConditions**](WaitingConditionsControllerApi.md#waitingConditions) | **GET** /api/users/WaitingConditionsController/waitingConditions | 

<a name="abandon"></a>
# **abandon**
> WaitingConditionsActionAck abandon(blockCode)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.WaitingConditionsControllerApi();
let blockCode = "blockCode_example"; // String | 

apiInstance.abandon(blockCode).then((data) => {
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

<a name="goOnWithout"></a>
# **goOnWithout**
> WaitingConditionsActionAck goOnWithout(blockCode, opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.WaitingConditionsControllerApi();
let blockCode = "blockCode_example"; // String | 
let opts = { 
  'body': ["body_example"] // [String] | 
};
apiInstance.goOnWithout(blockCode, opts).then((data) => {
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

<a name="waitingConditions"></a>
# **waitingConditions**
> [WaitingBlockView] waitingConditions(opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.WaitingConditionsControllerApi();
let opts = { 
  'processRequests': false // Boolean | 
};
apiInstance.waitingConditions(opts).then((data) => {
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

