# BrainClient.NestdaddySearchConfigurationControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteGNestdaddySearchApiCredentials**](NestdaddySearchConfigurationControllerApi.md#deleteGNestdaddySearchApiCredentials) | **POST** /api/admin/NestdaddySearchConfigurationController/deleteGNestdaddySearchApiCredentials | 
[**fastInsertNestdaddySearchApiCredentials**](NestdaddySearchConfigurationControllerApi.md#fastInsertNestdaddySearchApiCredentials) | **POST** /api/admin/NestdaddySearchConfigurationController/fastInsertNestdaddySearchApiCredentials | 
[**getNestdaddySearchApiCredentials**](NestdaddySearchConfigurationControllerApi.md#getNestdaddySearchApiCredentials) | **GET** /api/admin/NestdaddySearchConfigurationController/getNestdaddySearchApiCredentials | 
[**getNestdaddySearchStatus**](NestdaddySearchConfigurationControllerApi.md#getNestdaddySearchStatus) | **GET** /api/admin/NestdaddySearchConfigurationController/getNestdaddySearchStatus | 
[**insertGNestdaddySearchApiCredentials**](NestdaddySearchConfigurationControllerApi.md#insertGNestdaddySearchApiCredentials) | **POST** /api/admin/NestdaddySearchConfigurationController/insertGNestdaddySearchApiCredentials | 
[**searchGNestdaddySearchApiCredentialsByCode**](NestdaddySearchConfigurationControllerApi.md#searchGNestdaddySearchApiCredentialsByCode) | **GET** /api/admin/NestdaddySearchConfigurationController/searchGNestdaddySearchApiCredentialsByCode | 
[**updateGNestdaddySearchApiCredentials**](NestdaddySearchConfigurationControllerApi.md#updateGNestdaddySearchApiCredentials) | **POST** /api/admin/NestdaddySearchConfigurationController/updateGNestdaddySearchApiCredentials | 

<a name="deleteGNestdaddySearchApiCredentials"></a>
# **deleteGNestdaddySearchApiCredentials**
> deleteGNestdaddySearchApiCredentials(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.NestdaddySearchConfigurationControllerApi();
let body = new BrainClient.GNestdaddySearchApiCredentials(); // GNestdaddySearchApiCredentials | 

apiInstance.deleteGNestdaddySearchApiCredentials(body).then(() => {
  console.log('API called successfully.');
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GNestdaddySearchApiCredentials**](GNestdaddySearchApiCredentials.md)|  | 

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: Not defined

<a name="fastInsertNestdaddySearchApiCredentials"></a>
# **fastInsertNestdaddySearchApiCredentials**
> OperationStatusGNestdaddySearchApiCredentials fastInsertNestdaddySearchApiCredentials(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.NestdaddySearchConfigurationControllerApi();
let body = new BrainClient.NestdaddySearchConfig(); // NestdaddySearchConfig | 

apiInstance.fastInsertNestdaddySearchApiCredentials(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**NestdaddySearchConfig**](NestdaddySearchConfig.md)|  | 

### Return type

[**OperationStatusGNestdaddySearchApiCredentials**](OperationStatusGNestdaddySearchApiCredentials.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="getNestdaddySearchApiCredentials"></a>
# **getNestdaddySearchApiCredentials**
> [GNestdaddySearchApiCredentials] getNestdaddySearchApiCredentials()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.NestdaddySearchConfigurationControllerApi();
apiInstance.getNestdaddySearchApiCredentials().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GNestdaddySearchApiCredentials]**](GNestdaddySearchApiCredentials.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getNestdaddySearchStatus"></a>
# **getNestdaddySearchStatus**
> ComponentSetupStatus getNestdaddySearchStatus()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.NestdaddySearchConfigurationControllerApi();
apiInstance.getNestdaddySearchStatus().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**ComponentSetupStatus**](ComponentSetupStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="insertGNestdaddySearchApiCredentials"></a>
# **insertGNestdaddySearchApiCredentials**
> OperationStatusGNestdaddySearchApiCredentials insertGNestdaddySearchApiCredentials(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.NestdaddySearchConfigurationControllerApi();
let body = new BrainClient.GNestdaddySearchApiCredentials(); // GNestdaddySearchApiCredentials | 

apiInstance.insertGNestdaddySearchApiCredentials(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GNestdaddySearchApiCredentials**](GNestdaddySearchApiCredentials.md)|  | 

### Return type

[**OperationStatusGNestdaddySearchApiCredentials**](OperationStatusGNestdaddySearchApiCredentials.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="searchGNestdaddySearchApiCredentialsByCode"></a>
# **searchGNestdaddySearchApiCredentialsByCode**
> GNestdaddySearchApiCredentials searchGNestdaddySearchApiCredentialsByCode(code)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.NestdaddySearchConfigurationControllerApi();
let code = "code_example"; // String | 

apiInstance.searchGNestdaddySearchApiCredentialsByCode(code).then((data) => {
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

[**GNestdaddySearchApiCredentials**](GNestdaddySearchApiCredentials.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="updateGNestdaddySearchApiCredentials"></a>
# **updateGNestdaddySearchApiCredentials**
> OperationStatusGNestdaddySearchApiCredentials updateGNestdaddySearchApiCredentials(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.NestdaddySearchConfigurationControllerApi();
let body = new BrainClient.GNestdaddySearchApiCredentials(); // GNestdaddySearchApiCredentials | 

apiInstance.updateGNestdaddySearchApiCredentials(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GNestdaddySearchApiCredentials**](GNestdaddySearchApiCredentials.md)|  | 

### Return type

[**OperationStatusGNestdaddySearchApiCredentials**](OperationStatusGNestdaddySearchApiCredentials.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

