# BrainClient.ConfigMonsterControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**createConfigMonsterChat**](ConfigMonsterControllerApi.md#createConfigMonsterChat) | **POST** /api/admin/ConfigMonsterController/createConfigMonsterChat | 
[**getConfigMonsterPipelines**](ConfigMonsterControllerApi.md#getConfigMonsterPipelines) | **GET** /api/admin/ConfigMonsterController/getConfigMonsterPipelines | 
[**getMyConfigMonsterChats**](ConfigMonsterControllerApi.md#getMyConfigMonsterChats) | **GET** /api/admin/ConfigMonsterController/getMyConfigMonsterChats | 

<a name="createConfigMonsterChat"></a>
# **createConfigMonsterChat**
> GUserChatInfo createConfigMonsterChat(pipelineId)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ConfigMonsterControllerApi();
let pipelineId = "pipelineId_example"; // String | 

apiInstance.createConfigMonsterChat(pipelineId).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **pipelineId** | **String**|  | 

### Return type

[**GUserChatInfo**](GUserChatInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getConfigMonsterPipelines"></a>
# **getConfigMonsterPipelines**
> [ConfigMonsterPipelineInfo] getConfigMonsterPipelines()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ConfigMonsterControllerApi();
apiInstance.getConfigMonsterPipelines().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[ConfigMonsterPipelineInfo]**](ConfigMonsterPipelineInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getMyConfigMonsterChats"></a>
# **getMyConfigMonsterChats**
> [GUserChatInfo] getMyConfigMonsterChats()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ConfigMonsterControllerApi();
apiInstance.getMyConfigMonsterChats().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GUserChatInfo]**](GUserChatInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

