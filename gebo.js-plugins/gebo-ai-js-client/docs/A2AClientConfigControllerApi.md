# GeboAiClient.A2AClientConfigControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteA2AClientConfig**](A2AClientConfigControllerApi.md#deleteA2AClientConfig) | **DELETE** /api/admin/A2AClientConfigController/deleteA2AAgent | 
[**findByCodeA2AClientConfig**](A2AClientConfigControllerApi.md#findByCodeA2AClientConfig) | **GET** /api/admin/A2AClientConfigController/findByCode | 
[**insertA2AClientConfig**](A2AClientConfigControllerApi.md#insertA2AClientConfig) | **POST** /api/admin/A2AClientConfigController/insertA2AAgent | 
[**listA2AClientConfig**](A2AClientConfigControllerApi.md#listA2AClientConfig) | **GET** /api/admin/A2AClientConfigController/list | 
[**refreshAgentCardA2AClientConfig**](A2AClientConfigControllerApi.md#refreshAgentCardA2AClientConfig) | **POST** /api/admin/A2AClientConfigController/refreshAgentCard | 
[**testAndDiscoveryA2AClientConfig**](A2AClientConfigControllerApi.md#testAndDiscoveryA2AClientConfig) | **POST** /api/admin/A2AClientConfigController/testAndDiscovery | 
[**updateA2AClientConfig**](A2AClientConfigControllerApi.md#updateA2AClientConfig) | **POST** /api/admin/A2AClientConfigController/updateA2AAgent | 

<a name="deleteA2AClientConfig"></a>
# **deleteA2AClientConfig**
> OperationStatusBoolean deleteA2AClientConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.A2AClientConfigControllerApi();
let body = new GeboAiClient.A2ARemoteAgentConfig(); // A2ARemoteAgentConfig | 

apiInstance.deleteA2AClientConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**A2ARemoteAgentConfig**](A2ARemoteAgentConfig.md)|  | 

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findByCodeA2AClientConfig"></a>
# **findByCodeA2AClientConfig**
> OperationStatusA2ARemoteAgentConfig findByCodeA2AClientConfig(code)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.A2AClientConfigControllerApi();
let code = "code_example"; // String | 

apiInstance.findByCodeA2AClientConfig(code).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **code** | **String**|  | 

### Return type

[**OperationStatusA2ARemoteAgentConfig**](OperationStatusA2ARemoteAgentConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="insertA2AClientConfig"></a>
# **insertA2AClientConfig**
> OperationStatusA2ARemoteAgentConfig insertA2AClientConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.A2AClientConfigControllerApi();
let body = new GeboAiClient.A2ARemoteAgentConfig(); // A2ARemoteAgentConfig | 

apiInstance.insertA2AClientConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**A2ARemoteAgentConfig**](A2ARemoteAgentConfig.md)|  | 

### Return type

[**OperationStatusA2ARemoteAgentConfig**](OperationStatusA2ARemoteAgentConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="listA2AClientConfig"></a>
# **listA2AClientConfig**
> PagedModelA2ARemoteAgentConfig listA2AClientConfig(opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.A2AClientConfigControllerApi();
let opts = { 
  'page': 0, // Number | 
  'size': 20 // Number | 
};
apiInstance.listA2AClientConfig(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **page** | **Number**|  | [optional] [default to 0]
 **size** | **Number**|  | [optional] [default to 20]

### Return type

[**PagedModelA2ARemoteAgentConfig**](PagedModelA2ARemoteAgentConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="refreshAgentCardA2AClientConfig"></a>
# **refreshAgentCardA2AClientConfig**
> OperationStatusA2ARemoteAgentConfig refreshAgentCardA2AClientConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.A2AClientConfigControllerApi();
let body = new GeboAiClient.A2ARemoteAgentConfig(); // A2ARemoteAgentConfig | 

apiInstance.refreshAgentCardA2AClientConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**A2ARemoteAgentConfig**](A2ARemoteAgentConfig.md)|  | 

### Return type

[**OperationStatusA2ARemoteAgentConfig**](OperationStatusA2ARemoteAgentConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="testAndDiscoveryA2AClientConfig"></a>
# **testAndDiscoveryA2AClientConfig**
> OperationStatusA2ARemoteAgentConfig testAndDiscoveryA2AClientConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.A2AClientConfigControllerApi();
let body = new GeboAiClient.A2ARemoteAgentConfig(); // A2ARemoteAgentConfig | 

apiInstance.testAndDiscoveryA2AClientConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**A2ARemoteAgentConfig**](A2ARemoteAgentConfig.md)|  | 

### Return type

[**OperationStatusA2ARemoteAgentConfig**](OperationStatusA2ARemoteAgentConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateA2AClientConfig"></a>
# **updateA2AClientConfig**
> OperationStatusA2ARemoteAgentConfig updateA2AClientConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.A2AClientConfigControllerApi();
let body = new GeboAiClient.A2ARemoteAgentConfig(); // A2ARemoteAgentConfig | 

apiInstance.updateA2AClientConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**A2ARemoteAgentConfig**](A2ARemoteAgentConfig.md)|  | 

### Return type

[**OperationStatusA2ARemoteAgentConfig**](OperationStatusA2ARemoteAgentConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

