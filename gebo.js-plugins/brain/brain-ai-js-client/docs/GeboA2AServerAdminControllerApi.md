# BrainClient.GeboA2AServerAdminControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteA2AServer**](GeboA2AServerAdminControllerApi.md#deleteA2AServer) | **DELETE** /api/admin/GeboA2AServerAdminController/deleteA2AServer | 
[**findAllA2AServer**](GeboA2AServerAdminControllerApi.md#findAllA2AServer) | **GET** /api/admin/GeboA2AServerAdminController/findAll | 
[**findByCodeA2AServer**](GeboA2AServerAdminControllerApi.md#findByCodeA2AServer) | **GET** /api/admin/GeboA2AServerAdminController/findByCode | 
[**getExportKindsA2AServer**](GeboA2AServerAdminControllerApi.md#getExportKindsA2AServer) | **GET** /api/admin/GeboA2AServerAdminController/getExportKinds | 
[**insertA2AServer**](GeboA2AServerAdminControllerApi.md#insertA2AServer) | **POST** /api/admin/GeboA2AServerAdminController/insertA2AServer | 
[**updateA2AServer**](GeboA2AServerAdminControllerApi.md#updateA2AServer) | **POST** /api/admin/GeboA2AServerAdminController/updateA2AServer | 

<a name="deleteA2AServer"></a>
# **deleteA2AServer**
> OperationStatusBoolean deleteA2AServer(code)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboA2AServerAdminControllerApi();
let code = "code_example"; // String | 

apiInstance.deleteA2AServer(code).then((data) => {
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

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findAllA2AServer"></a>
# **findAllA2AServer**
> [A2AServerConfig] findAllA2AServer()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboA2AServerAdminControllerApi();
apiInstance.findAllA2AServer().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[A2AServerConfig]**](A2AServerConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findByCodeA2AServer"></a>
# **findByCodeA2AServer**
> OperationStatusA2AServerConfig findByCodeA2AServer(code)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboA2AServerAdminControllerApi();
let code = "code_example"; // String | 

apiInstance.findByCodeA2AServer(code).then((data) => {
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

[**OperationStatusA2AServerConfig**](OperationStatusA2AServerConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getExportKindsA2AServer"></a>
# **getExportKindsA2AServer**
> A2AExportKinds getExportKindsA2AServer()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboA2AServerAdminControllerApi();
apiInstance.getExportKindsA2AServer().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**A2AExportKinds**](A2AExportKinds.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="insertA2AServer"></a>
# **insertA2AServer**
> OperationStatusA2AServerConfig insertA2AServer(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboA2AServerAdminControllerApi();
let body = new BrainClient.A2AServerConfig(); // A2AServerConfig | 

apiInstance.insertA2AServer(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**A2AServerConfig**](A2AServerConfig.md)|  | 

### Return type

[**OperationStatusA2AServerConfig**](OperationStatusA2AServerConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateA2AServer"></a>
# **updateA2AServer**
> OperationStatusA2AServerConfig updateA2AServer(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboA2AServerAdminControllerApi();
let body = new BrainClient.A2AServerConfig(); // A2AServerConfig | 

apiInstance.updateA2AServer(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**A2AServerConfig**](A2AServerConfig.md)|  | 

### Return type

[**OperationStatusA2AServerConfig**](OperationStatusA2AServerConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

