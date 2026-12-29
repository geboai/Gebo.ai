# BrainClient.GeboChatPipelinesControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**executeChatPipeline**](GeboChatPipelinesControllerApi.md#executeChatPipeline) | **POST** /api/users/GeboChatPipelinesController/executeChatPipeline | 
[**executeDefaultChatPipeline**](GeboChatPipelinesControllerApi.md#executeDefaultChatPipeline) | **POST** /api/users/GeboChatPipelinesController/executeDefaultChatPipeline | 
[**executeDefaultRespawnAgenticChat**](GeboChatPipelinesControllerApi.md#executeDefaultRespawnAgenticChat) | **POST** /api/users/GeboChatPipelinesController/executeDefaultRespawnAgenticChat | 
[**executeRespawnAgenticChat**](GeboChatPipelinesControllerApi.md#executeRespawnAgenticChat) | **POST** /api/users/GeboChatPipelinesController/executeRespawnAgenticChat | 
[**generateConversationOpening**](GeboChatPipelinesControllerApi.md#generateConversationOpening) | **POST** /api/users/GeboChatPipelinesController/generateConversationOpening | 
[**getConversationOpening**](GeboChatPipelinesControllerApi.md#getConversationOpening) | **GET** /api/users/GeboChatPipelinesController/conversationOpening | 
[**getDefaultPersonalPipelinesChatMenu**](GeboChatPipelinesControllerApi.md#getDefaultPersonalPipelinesChatMenu) | **GET** /api/users/GeboChatPipelinesController/defaultPersonalPipelinesChatMenu | 
[**getPersonalPipelinesChatMenu**](GeboChatPipelinesControllerApi.md#getPersonalPipelinesChatMenu) | **GET** /api/users/GeboChatPipelinesController/personalPipelinesChatMenu | 
[**pendingNetworkOfAgentsSuspension**](GeboChatPipelinesControllerApi.md#pendingNetworkOfAgentsSuspension) | **GET** /api/users/GeboChatPipelinesController/pendingNetworkOfAgentsSuspension | 
[**stopChatPipeline**](GeboChatPipelinesControllerApi.md#stopChatPipeline) | **GET** /api/users/GeboChatPipelinesController/stopChatPipeline | 
[**streamChatPipeline**](GeboChatPipelinesControllerApi.md#streamChatPipeline) | **POST** /api/users/GeboChatPipelinesController/streamChatPipeline | 
[**streamDefaultChatPipeline**](GeboChatPipelinesControllerApi.md#streamDefaultChatPipeline) | **POST** /api/users/GeboChatPipelinesController/streamDefaultChatPipeline | 
[**streamDefaultRespawnAgenticChat**](GeboChatPipelinesControllerApi.md#streamDefaultRespawnAgenticChat) | **POST** /api/users/GeboChatPipelinesController/streamDefaultRespawnAgenticChat | 
[**streamRespawnAgenticChat**](GeboChatPipelinesControllerApi.md#streamRespawnAgenticChat) | **POST** /api/users/GeboChatPipelinesController/streamRespawnAgenticChat | 

<a name="executeChatPipeline"></a>
# **executeChatPipeline**
> GeboChatResponse executeChatPipeline(body, opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatPipelinesControllerApi();
let body = new BrainClient.PipelineRequestBody(); // PipelineRequestBody | 
let opts = { 
  'pipelineCode': "pipelineCode_example" // String | 
};
apiInstance.executeChatPipeline(body, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**PipelineRequestBody**](PipelineRequestBody.md)|  | 
 **pipelineCode** | **String**|  | [optional] 

### Return type

[**GeboChatResponse**](GeboChatResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="executeDefaultChatPipeline"></a>
# **executeDefaultChatPipeline**
> GeboChatResponse executeDefaultChatPipeline(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatPipelinesControllerApi();
let body = new BrainClient.PipelineRequestBody(); // PipelineRequestBody | 

apiInstance.executeDefaultChatPipeline(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**PipelineRequestBody**](PipelineRequestBody.md)|  | 

### Return type

[**GeboChatResponse**](GeboChatResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="executeDefaultRespawnAgenticChat"></a>
# **executeDefaultRespawnAgenticChat**
> GeboChatResponse executeDefaultRespawnAgenticChat(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatPipelinesControllerApi();
let body = new BrainClient.PipelineRequestBody(); // PipelineRequestBody | 

apiInstance.executeDefaultRespawnAgenticChat(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**PipelineRequestBody**](PipelineRequestBody.md)|  | 

### Return type

[**GeboChatResponse**](GeboChatResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="executeRespawnAgenticChat"></a>
# **executeRespawnAgenticChat**
> GeboChatResponse executeRespawnAgenticChat(body, opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatPipelinesControllerApi();
let body = new BrainClient.PipelineRequestBody(); // PipelineRequestBody | 
let opts = { 
  'pipelineCode': "pipelineCode_example" // String | 
};
apiInstance.executeRespawnAgenticChat(body, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**PipelineRequestBody**](PipelineRequestBody.md)|  | 
 **pipelineCode** | **String**|  | [optional] 

### Return type

[**GeboChatResponse**](GeboChatResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="generateConversationOpening"></a>
# **generateConversationOpening**
> ConversationOpening generateConversationOpening(opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatPipelinesControllerApi();
let opts = { 
  'chatProfileCode': "chatProfileCode_example", // String | 
  'pipelineCode': "pipelineCode_example", // String | 
  'languageCode': "languageCode_example" // String | 
};
apiInstance.generateConversationOpening(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **chatProfileCode** | **String**|  | [optional] 
 **pipelineCode** | **String**|  | [optional] 
 **languageCode** | **String**|  | [optional] 

### Return type

[**ConversationOpening**](ConversationOpening.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getConversationOpening"></a>
# **getConversationOpening**
> ConversationOpening getConversationOpening(opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatPipelinesControllerApi();
let opts = { 
  'chatProfileCode': "chatProfileCode_example", // String | 
  'pipelineCode': "pipelineCode_example" // String | 
};
apiInstance.getConversationOpening(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **chatProfileCode** | **String**|  | [optional] 
 **pipelineCode** | **String**|  | [optional] 

### Return type

[**ConversationOpening**](ConversationOpening.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getDefaultPersonalPipelinesChatMenu"></a>
# **getDefaultPersonalPipelinesChatMenu**
> [PipelineChatMenu] getDefaultPersonalPipelinesChatMenu(chatProfileCode)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatPipelinesControllerApi();
let chatProfileCode = "chatProfileCode_example"; // String | 

apiInstance.getDefaultPersonalPipelinesChatMenu(chatProfileCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **chatProfileCode** | **String**|  | 

### Return type

[**[PipelineChatMenu]**](PipelineChatMenu.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getPersonalPipelinesChatMenu"></a>
# **getPersonalPipelinesChatMenu**
> [PipelineChatMenu] getPersonalPipelinesChatMenu(opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatPipelinesControllerApi();
let opts = { 
  'chatProfileCode': "chatProfileCode_example", // String | 
  'pipelineCode': "pipelineCode_example" // String | 
};
apiInstance.getPersonalPipelinesChatMenu(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **chatProfileCode** | **String**|  | [optional] 
 **pipelineCode** | **String**|  | [optional] 

### Return type

[**[PipelineChatMenu]**](PipelineChatMenu.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="pendingNetworkOfAgentsSuspension"></a>
# **pendingNetworkOfAgentsSuspension**
> NetworkOfAgentsSuspendedState pendingNetworkOfAgentsSuspension(userChatContextCode)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatPipelinesControllerApi();
let userChatContextCode = "userChatContextCode_example"; // String | 

apiInstance.pendingNetworkOfAgentsSuspension(userChatContextCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **userChatContextCode** | **String**|  | 

### Return type

[**NetworkOfAgentsSuspendedState**](NetworkOfAgentsSuspendedState.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="stopChatPipeline"></a>
# **stopChatPipeline**
> stopChatPipeline(userChatContextCode)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatPipelinesControllerApi();
let userChatContextCode = "userChatContextCode_example"; // String | 

apiInstance.stopChatPipeline(userChatContextCode).then(() => {
  console.log('API called successfully.');
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **userChatContextCode** | **String**|  | 

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: Not defined

<a name="streamChatPipeline"></a>
# **streamChatPipeline**
> [GeboChatMessageEnvelope] streamChatPipeline(body, opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatPipelinesControllerApi();
let body = new BrainClient.PipelineRequestBody(); // PipelineRequestBody | 
let opts = { 
  'pipelineCode': "pipelineCode_example" // String | 
};
apiInstance.streamChatPipeline(body, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**PipelineRequestBody**](PipelineRequestBody.md)|  | 
 **pipelineCode** | **String**|  | [optional] 

### Return type

[**[GeboChatMessageEnvelope]**](GeboChatMessageEnvelope.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: text/event-stream

<a name="streamDefaultChatPipeline"></a>
# **streamDefaultChatPipeline**
> [GeboChatMessageEnvelope] streamDefaultChatPipeline(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatPipelinesControllerApi();
let body = new BrainClient.PipelineRequestBody(); // PipelineRequestBody | 

apiInstance.streamDefaultChatPipeline(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**PipelineRequestBody**](PipelineRequestBody.md)|  | 

### Return type

[**[GeboChatMessageEnvelope]**](GeboChatMessageEnvelope.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: text/event-stream

<a name="streamDefaultRespawnAgenticChat"></a>
# **streamDefaultRespawnAgenticChat**
> [GeboChatMessageEnvelope] streamDefaultRespawnAgenticChat(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatPipelinesControllerApi();
let body = new BrainClient.PipelineRequestBody(); // PipelineRequestBody | 

apiInstance.streamDefaultRespawnAgenticChat(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**PipelineRequestBody**](PipelineRequestBody.md)|  | 

### Return type

[**[GeboChatMessageEnvelope]**](GeboChatMessageEnvelope.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: text/event-stream

<a name="streamRespawnAgenticChat"></a>
# **streamRespawnAgenticChat**
> [GeboChatMessageEnvelope] streamRespawnAgenticChat(body, opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatPipelinesControllerApi();
let body = new BrainClient.PipelineRequestBody(); // PipelineRequestBody | 
let opts = { 
  'pipelineCode': "pipelineCode_example" // String | 
};
apiInstance.streamRespawnAgenticChat(body, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**PipelineRequestBody**](PipelineRequestBody.md)|  | 
 **pipelineCode** | **String**|  | [optional] 

### Return type

[**[GeboChatMessageEnvelope]**](GeboChatMessageEnvelope.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: text/event-stream

