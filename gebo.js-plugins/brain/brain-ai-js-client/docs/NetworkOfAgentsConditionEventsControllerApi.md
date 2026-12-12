# BrainClient.NetworkOfAgentsConditionEventsControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**conditionEventStatus**](NetworkOfAgentsConditionEventsControllerApi.md#conditionEventStatus) | **GET** /api/users/NetworkOfAgentsConditionEventsController/conditionEventStatus | 
[**deliverConditionEvent**](NetworkOfAgentsConditionEventsControllerApi.md#deliverConditionEvent) | **POST** /api/users/NetworkOfAgentsConditionEventsController/deliverConditionEvent | 

<a name="conditionEventStatus"></a>
# **conditionEventStatus**
> ConditionEventView conditionEventStatus(opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.NetworkOfAgentsConditionEventsControllerApi();
let opts = { 
  'correlationId': "correlationId_example", // String | 
  'sessionCode': "sessionCode_example", // String | 
  'conditionId': "conditionId_example", // String | 
  'externalSystem': "externalSystem_example", // String | 
  'externalSessionKey': "externalSessionKey_example" // String | 
};
apiInstance.conditionEventStatus(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **correlationId** | **String**|  | [optional] 
 **sessionCode** | **String**|  | [optional] 
 **conditionId** | **String**|  | [optional] 
 **externalSystem** | **String**|  | [optional] 
 **externalSessionKey** | **String**|  | [optional] 

### Return type

[**ConditionEventView**](ConditionEventView.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="deliverConditionEvent"></a>
# **deliverConditionEvent**
> ConditionEventAck deliverConditionEvent(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.NetworkOfAgentsConditionEventsControllerApi();
let body = new BrainClient.ConditionEvent(); // ConditionEvent | 

apiInstance.deliverConditionEvent(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ConditionEvent**](ConditionEvent.md)|  | 

### Return type

[**ConditionEventAck**](ConditionEventAck.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

