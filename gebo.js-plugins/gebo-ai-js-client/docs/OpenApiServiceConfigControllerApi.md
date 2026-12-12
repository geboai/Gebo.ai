# GeboAiClient.OpenApiServiceConfigControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteOpenApiServiceConfig**](OpenApiServiceConfigControllerApi.md#deleteOpenApiServiceConfig) | **DELETE** /api/admin/OpenApiServiceConfigController/deleteOpenApiServiceConfig | 
[**findOpenApiServiceConfigByCode**](OpenApiServiceConfigControllerApi.md#findOpenApiServiceConfigByCode) | **GET** /api/admin/OpenApiServiceConfigController/findOpenApiServiceConfigByCode | 
[**getOpenApiDefaultRequestTimeoutSeconds**](OpenApiServiceConfigControllerApi.md#getOpenApiDefaultRequestTimeoutSeconds) | **GET** /api/admin/OpenApiServiceConfigController/getOpenApiDefaultRequestTimeoutSeconds | 
[**insertOpenApiServiceConfig**](OpenApiServiceConfigControllerApi.md#insertOpenApiServiceConfig) | **POST** /api/admin/OpenApiServiceConfigController/insertOpenApiServiceConfig | 
[**listOpenApiServiceConfig**](OpenApiServiceConfigControllerApi.md#listOpenApiServiceConfig) | **POST** /api/admin/OpenApiServiceConfigController/listOpenApiServiceConfig | 
[**readOpenApiDescription**](OpenApiServiceConfigControllerApi.md#readOpenApiDescription) | **POST** /api/admin/OpenApiServiceConfigController/readOpenApiDescription | 
[**updateOpenApiServiceConfig**](OpenApiServiceConfigControllerApi.md#updateOpenApiServiceConfig) | **POST** /api/admin/OpenApiServiceConfigController/updateOpenApiServiceConfig | 

<a name="deleteOpenApiServiceConfig"></a>
# **deleteOpenApiServiceConfig**
> OperationStatusBoolean deleteOpenApiServiceConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenApiServiceConfigControllerApi();
let body = new GeboAiClient.OpenApiServiceConfig(); // OpenApiServiceConfig | 

apiInstance.deleteOpenApiServiceConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**OpenApiServiceConfig**](OpenApiServiceConfig.md)|  | 

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findOpenApiServiceConfigByCode"></a>
# **findOpenApiServiceConfigByCode**
> OperationStatusOpenApiServiceConfig findOpenApiServiceConfigByCode(code)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenApiServiceConfigControllerApi();
let code = "code_example"; // String | 

apiInstance.findOpenApiServiceConfigByCode(code).then((data) => {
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

[**OperationStatusOpenApiServiceConfig**](OperationStatusOpenApiServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getOpenApiDefaultRequestTimeoutSeconds"></a>
# **getOpenApiDefaultRequestTimeoutSeconds**
> &#x27;Number&#x27; getOpenApiDefaultRequestTimeoutSeconds()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenApiServiceConfigControllerApi();
apiInstance.getOpenApiDefaultRequestTimeoutSeconds().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

**&#x27;Number&#x27;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="insertOpenApiServiceConfig"></a>
# **insertOpenApiServiceConfig**
> OperationStatusOpenApiServiceConfig insertOpenApiServiceConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenApiServiceConfigControllerApi();
let body = new GeboAiClient.OpenApiServiceConfig(); // OpenApiServiceConfig | 

apiInstance.insertOpenApiServiceConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**OpenApiServiceConfig**](OpenApiServiceConfig.md)|  | 

### Return type

[**OperationStatusOpenApiServiceConfig**](OperationStatusOpenApiServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="listOpenApiServiceConfig"></a>
# **listOpenApiServiceConfig**
> PagedModelOpenApiServiceConfig listOpenApiServiceConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenApiServiceConfigControllerApi();
let body = new GeboAiClient.DataPage(); // DataPage | 

apiInstance.listOpenApiServiceConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**DataPage**](DataPage.md)|  | 

### Return type

[**PagedModelOpenApiServiceConfig**](PagedModelOpenApiServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="readOpenApiDescription"></a>
# **readOpenApiDescription**
> OperationStatusOpenApiServiceConfig readOpenApiDescription(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenApiServiceConfigControllerApi();
let body = new GeboAiClient.OpenApiServiceConfig(); // OpenApiServiceConfig | 

apiInstance.readOpenApiDescription(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**OpenApiServiceConfig**](OpenApiServiceConfig.md)|  | 

### Return type

[**OperationStatusOpenApiServiceConfig**](OperationStatusOpenApiServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateOpenApiServiceConfig"></a>
# **updateOpenApiServiceConfig**
> OperationStatusOpenApiServiceConfig updateOpenApiServiceConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenApiServiceConfigControllerApi();
let body = new GeboAiClient.OpenApiServiceConfig(); // OpenApiServiceConfig | 

apiInstance.updateOpenApiServiceConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**OpenApiServiceConfig**](OpenApiServiceConfig.md)|  | 

### Return type

[**OperationStatusOpenApiServiceConfig**](OperationStatusOpenApiServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

