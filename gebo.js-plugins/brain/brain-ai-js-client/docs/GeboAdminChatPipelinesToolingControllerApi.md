# BrainClient.GeboAdminChatPipelinesToolingControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**getPipelinesTooling**](GeboAdminChatPipelinesToolingControllerApi.md#getPipelinesTooling) | **GET** /api/admin/GeboAdminChatPipelinesToolingController/getPipelinesTooling | 
[**saveStepTooling**](GeboAdminChatPipelinesToolingControllerApi.md#saveStepTooling) | **POST** /api/admin/GeboAdminChatPipelinesToolingController/saveStepTooling | 

<a name="getPipelinesTooling"></a>
# **getPipelinesTooling**
> [PipelineToolingInfo] getPipelinesTooling()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminChatPipelinesToolingControllerApi();
apiInstance.getPipelinesTooling().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[PipelineToolingInfo]**](PipelineToolingInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="saveStepTooling"></a>
# **saveStepTooling**
> PipelineStepToolingInfo saveStepTooling(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminChatPipelinesToolingControllerApi();
let body = new BrainClient.PipelineStepToolingUpdate(); // PipelineStepToolingUpdate | 

apiInstance.saveStepTooling(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**PipelineStepToolingUpdate**](PipelineStepToolingUpdate.md)|  | 

### Return type

[**PipelineStepToolingInfo**](PipelineStepToolingInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

