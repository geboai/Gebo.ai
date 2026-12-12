# GeboAiClient.AgenticChatDefaultNetworksAdminControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**getAgenticChatDefaultNetworks**](AgenticChatDefaultNetworksAdminControllerApi.md#getAgenticChatDefaultNetworks) | **GET** /api/admin/AgenticChatDefaultNetworksAdminController/getAgenticChatDefaultNetworks | 
[**getChoosableChatNetworksOfAgents**](AgenticChatDefaultNetworksAdminControllerApi.md#getChoosableChatNetworksOfAgents) | **GET** /api/admin/AgenticChatDefaultNetworksAdminController/getChoosableChatNetworksOfAgents | 
[**isAgenticChatNetworksEnabled**](AgenticChatDefaultNetworksAdminControllerApi.md#isAgenticChatNetworksEnabled) | **GET** /api/admin/AgenticChatDefaultNetworksAdminController/isAgenticChatNetworksEnabled | 
[**resetAgenticChatDefaultNetwork**](AgenticChatDefaultNetworksAdminControllerApi.md#resetAgenticChatDefaultNetwork) | **POST** /api/admin/AgenticChatDefaultNetworksAdminController/resetAgenticChatDefaultNetwork | 
[**setAgenticChatDefaultNetwork**](AgenticChatDefaultNetworksAdminControllerApi.md#setAgenticChatDefaultNetwork) | **POST** /api/admin/AgenticChatDefaultNetworksAdminController/setAgenticChatDefaultNetwork | 

<a name="getAgenticChatDefaultNetworks"></a>
# **getAgenticChatDefaultNetworks**
> [AgenticChatDefaultNetworkInfo] getAgenticChatDefaultNetworks()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.AgenticChatDefaultNetworksAdminControllerApi();
apiInstance.getAgenticChatDefaultNetworks().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[AgenticChatDefaultNetworkInfo]**](AgenticChatDefaultNetworkInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getChoosableChatNetworksOfAgents"></a>
# **getChoosableChatNetworksOfAgents**
> [GAgentsNetwork] getChoosableChatNetworksOfAgents(pipelineType)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.AgenticChatDefaultNetworksAdminControllerApi();
let pipelineType = "pipelineType_example"; // String | 

apiInstance.getChoosableChatNetworksOfAgents(pipelineType).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **pipelineType** | **String**|  | 

### Return type

[**[GAgentsNetwork]**](GAgentsNetwork.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="isAgenticChatNetworksEnabled"></a>
# **isAgenticChatNetworksEnabled**
> &#x27;Boolean&#x27; isAgenticChatNetworksEnabled()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.AgenticChatDefaultNetworksAdminControllerApi();
apiInstance.isAgenticChatNetworksEnabled().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

**&#x27;Boolean&#x27;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="resetAgenticChatDefaultNetwork"></a>
# **resetAgenticChatDefaultNetwork**
> OperationStatusAgenticChatDefaultNetworkInfo resetAgenticChatDefaultNetwork(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.AgenticChatDefaultNetworksAdminControllerApi();
let body = new GeboAiClient.AgenticChatDefaultNetworkRequest(); // AgenticChatDefaultNetworkRequest | 

apiInstance.resetAgenticChatDefaultNetwork(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**AgenticChatDefaultNetworkRequest**](AgenticChatDefaultNetworkRequest.md)|  | 

### Return type

[**OperationStatusAgenticChatDefaultNetworkInfo**](OperationStatusAgenticChatDefaultNetworkInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="setAgenticChatDefaultNetwork"></a>
# **setAgenticChatDefaultNetwork**
> OperationStatusAgenticChatDefaultNetworkInfo setAgenticChatDefaultNetwork(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.AgenticChatDefaultNetworksAdminControllerApi();
let body = new GeboAiClient.AgenticChatDefaultNetworkRequest(); // AgenticChatDefaultNetworkRequest | 

apiInstance.setAgenticChatDefaultNetwork(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**AgenticChatDefaultNetworkRequest**](AgenticChatDefaultNetworkRequest.md)|  | 

### Return type

[**OperationStatusAgenticChatDefaultNetworkInfo**](OperationStatusAgenticChatDefaultNetworkInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

