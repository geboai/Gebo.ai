# GeboAiClient.SoapServiceConfigControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteSoapServiceConfig**](SoapServiceConfigControllerApi.md#deleteSoapServiceConfig) | **DELETE** /api/admin/SoapServiceConfigController/deleteSoapServiceConfig | 
[**findSoapServiceConfigByCode**](SoapServiceConfigControllerApi.md#findSoapServiceConfigByCode) | **GET** /api/admin/SoapServiceConfigController/findSoapServiceConfigByCode | 
[**getSoapDefaultRequestTimeoutSeconds**](SoapServiceConfigControllerApi.md#getSoapDefaultRequestTimeoutSeconds) | **GET** /api/admin/SoapServiceConfigController/getSoapDefaultRequestTimeoutSeconds | 
[**insertSoapServiceConfig**](SoapServiceConfigControllerApi.md#insertSoapServiceConfig) | **POST** /api/admin/SoapServiceConfigController/insertSoapServiceConfig | 
[**listSoapServiceConfig**](SoapServiceConfigControllerApi.md#listSoapServiceConfig) | **POST** /api/admin/SoapServiceConfigController/listSoapServiceConfig | 
[**readSoapDescription**](SoapServiceConfigControllerApi.md#readSoapDescription) | **POST** /api/admin/SoapServiceConfigController/readSoapDescription | 
[**updateSoapServiceConfig**](SoapServiceConfigControllerApi.md#updateSoapServiceConfig) | **POST** /api/admin/SoapServiceConfigController/updateSoapServiceConfig | 

<a name="deleteSoapServiceConfig"></a>
# **deleteSoapServiceConfig**
> OperationStatusBoolean deleteSoapServiceConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SoapServiceConfigControllerApi();
let body = new GeboAiClient.SoapServiceConfig(); // SoapServiceConfig | 

apiInstance.deleteSoapServiceConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**SoapServiceConfig**](SoapServiceConfig.md)|  | 

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findSoapServiceConfigByCode"></a>
# **findSoapServiceConfigByCode**
> OperationStatusSoapServiceConfig findSoapServiceConfigByCode(code)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SoapServiceConfigControllerApi();
let code = "code_example"; // String | 

apiInstance.findSoapServiceConfigByCode(code).then((data) => {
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

[**OperationStatusSoapServiceConfig**](OperationStatusSoapServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getSoapDefaultRequestTimeoutSeconds"></a>
# **getSoapDefaultRequestTimeoutSeconds**
> &#x27;Number&#x27; getSoapDefaultRequestTimeoutSeconds()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SoapServiceConfigControllerApi();
apiInstance.getSoapDefaultRequestTimeoutSeconds().then((data) => {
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

<a name="insertSoapServiceConfig"></a>
# **insertSoapServiceConfig**
> OperationStatusSoapServiceConfig insertSoapServiceConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SoapServiceConfigControllerApi();
let body = new GeboAiClient.SoapServiceConfig(); // SoapServiceConfig | 

apiInstance.insertSoapServiceConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**SoapServiceConfig**](SoapServiceConfig.md)|  | 

### Return type

[**OperationStatusSoapServiceConfig**](OperationStatusSoapServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="listSoapServiceConfig"></a>
# **listSoapServiceConfig**
> PagedModelSoapServiceConfig listSoapServiceConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SoapServiceConfigControllerApi();
let body = new GeboAiClient.DataPage(); // DataPage | 

apiInstance.listSoapServiceConfig(body).then((data) => {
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

[**PagedModelSoapServiceConfig**](PagedModelSoapServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="readSoapDescription"></a>
# **readSoapDescription**
> OperationStatusSoapServiceConfig readSoapDescription(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SoapServiceConfigControllerApi();
let body = new GeboAiClient.SoapServiceConfig(); // SoapServiceConfig | 

apiInstance.readSoapDescription(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**SoapServiceConfig**](SoapServiceConfig.md)|  | 

### Return type

[**OperationStatusSoapServiceConfig**](OperationStatusSoapServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateSoapServiceConfig"></a>
# **updateSoapServiceConfig**
> OperationStatusSoapServiceConfig updateSoapServiceConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SoapServiceConfigControllerApi();
let body = new GeboAiClient.SoapServiceConfig(); // SoapServiceConfig | 

apiInstance.updateSoapServiceConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**SoapServiceConfig**](SoapServiceConfig.md)|  | 

### Return type

[**OperationStatusSoapServiceConfig**](OperationStatusSoapServiceConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

