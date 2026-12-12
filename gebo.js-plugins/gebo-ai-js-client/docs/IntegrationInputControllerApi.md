# GeboAiClient.IntegrationInputControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**publishContents**](IntegrationInputControllerApi.md#publishContents) | **PUT** /api/application/IntegrationInputController/publishContents | 
[**publishSync**](IntegrationInputControllerApi.md#publishSync) | **GET** /api/application/IntegrationInputController/publishSync | 
[**spoolDocumentEnvelope**](IntegrationInputControllerApi.md#spoolDocumentEnvelope) | **POST** /api/application/IntegrationInputController/spoolDocument | 
[**spoolDocumentFile**](IntegrationInputControllerApi.md#spoolDocumentFile) | **PUT** /api/application/IntegrationInputController/spoolDocument | 

<a name="publishContents"></a>
# **publishContents**
> JobTicket publishContents(body, endpointCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.IntegrationInputControllerApi();
let body = [new GeboAiClient.JobTicket()]; // [JobTicket] | 
let endpointCode = "endpointCode_example"; // String | 

apiInstance.publishContents(body, endpointCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**[JobTicket]**](JobTicket.md)|  | 
 **endpointCode** | **String**|  | 

### Return type

[**JobTicket**](JobTicket.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="publishSync"></a>
# **publishSync**
> JobTicket publishSync(endpointCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.IntegrationInputControllerApi();
let endpointCode = "endpointCode_example"; // String | 

apiInstance.publishSync(endpointCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **endpointCode** | **String**|  | 

### Return type

[**JobTicket**](JobTicket.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="spoolDocumentEnvelope"></a>
# **spoolDocumentEnvelope**
> JobTicket spoolDocumentEnvelope(body, endpointCode, relativePath)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.IntegrationInputControllerApi();
let body = new GeboAiClient.IntegrationDocumentEnvelop(); // IntegrationDocumentEnvelop | 
let endpointCode = "endpointCode_example"; // String | 
let relativePath = "relativePath_example"; // String | 

apiInstance.spoolDocumentEnvelope(body, endpointCode, relativePath).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**IntegrationDocumentEnvelop**](IntegrationDocumentEnvelop.md)|  | 
 **endpointCode** | **String**|  | 
 **relativePath** | **String**|  | 

### Return type

[**JobTicket**](JobTicket.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="spoolDocumentFile"></a>
# **spoolDocumentFile**
> JobTicket spoolDocumentFile(file, endpointCode, relativePath)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.IntegrationInputControllerApi();
let file = "file_example"; // Blob | 
let endpointCode = "endpointCode_example"; // String | 
let relativePath = "relativePath_example"; // String | 

apiInstance.spoolDocumentFile(file, endpointCode, relativePath).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **file** | **Blob**|  | 
 **endpointCode** | **String**|  | 
 **relativePath** | **String**|  | 

### Return type

[**JobTicket**](JobTicket.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: multipart/form-data
 - **Accept**: application/json

