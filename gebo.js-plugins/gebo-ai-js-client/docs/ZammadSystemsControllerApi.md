# GeboAiClient.ZammadSystemsControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteZammadEndpoint**](ZammadSystemsControllerApi.md#deleteZammadEndpoint) | **POST** /api/admin/ZammadSystemsController/deleteZammadEndpoint | 
[**deleteZammadSystem**](ZammadSystemsControllerApi.md#deleteZammadSystem) | **POST** /api/admin/ZammadSystemsController/deleteZammadSystem | 
[**fastZammadConfig**](ZammadSystemsControllerApi.md#fastZammadConfig) | **POST** /api/admin/ZammadSystemsController/fastZammadConfig | 
[**findZammadEndpointByCode**](ZammadSystemsControllerApi.md#findZammadEndpointByCode) | **GET** /api/admin/ZammadSystemsController/findZammadEndpointByCode | 
[**findZammadEndpointsByProject**](ZammadSystemsControllerApi.md#findZammadEndpointsByProject) | **GET** /api/admin/ZammadSystemsController/findZammadEndpointsByProject | 
[**findZammadEndpointsByQbe**](ZammadSystemsControllerApi.md#findZammadEndpointsByQbe) | **POST** /api/admin/ZammadSystemsController/findZammadEndpointsByQbe | 
[**findZammadSystemByCode**](ZammadSystemsControllerApi.md#findZammadSystemByCode) | **GET** /api/admin/ZammadSystemsController/findZammadSystemByCode | 
[**getZammadSystemType**](ZammadSystemsControllerApi.md#getZammadSystemType) | **GET** /api/admin/ZammadSystemsController/getZammadSystemType | 
[**getZammadSystems**](ZammadSystemsControllerApi.md#getZammadSystems) | **GET** /api/admin/ZammadSystemsController/getZammadSystems | 
[**insertZammadEndpoint**](ZammadSystemsControllerApi.md#insertZammadEndpoint) | **POST** /api/admin/ZammadSystemsController/insertZammadEndpoint | 
[**insertZammadSystem**](ZammadSystemsControllerApi.md#insertZammadSystem) | **POST** /api/admin/ZammadSystemsController/insertZammadSystem | 
[**publishZammadEndpoint**](ZammadSystemsControllerApi.md#publishZammadEndpoint) | **POST** /api/admin/ZammadSystemsController/publishZammadEndpoint | 
[**testZammadSystem**](ZammadSystemsControllerApi.md#testZammadSystem) | **POST** /api/admin/ZammadSystemsController/testZammadSystem | 
[**updateZammadEndpoint**](ZammadSystemsControllerApi.md#updateZammadEndpoint) | **POST** /api/admin/ZammadSystemsController/updateZammadEndpoint | 
[**updateZammadSystem**](ZammadSystemsControllerApi.md#updateZammadSystem) | **POST** /api/admin/ZammadSystemsController/updateZammadSystem | 

<a name="deleteZammadEndpoint"></a>
# **deleteZammadEndpoint**
> deleteZammadEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSystemsControllerApi();
let body = new GeboAiClient.GZammadProjectEndpoint(); // GZammadProjectEndpoint | 

apiInstance.deleteZammadEndpoint(body).then(() => {
  console.log('API called successfully.');
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GZammadProjectEndpoint**](GZammadProjectEndpoint.md)|  | 

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: Not defined

<a name="deleteZammadSystem"></a>
# **deleteZammadSystem**
> deleteZammadSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSystemsControllerApi();
let body = new GeboAiClient.GZammadSystem(); // GZammadSystem | 

apiInstance.deleteZammadSystem(body).then(() => {
  console.log('API called successfully.');
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GZammadSystem**](GZammadSystem.md)|  | 

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: Not defined

<a name="fastZammadConfig"></a>
# **fastZammadConfig**
> OperationStatusGZammadSystem fastZammadConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSystemsControllerApi();
let body = new GeboAiClient.FastZammadSystemInsertRequest(); // FastZammadSystemInsertRequest | 

apiInstance.fastZammadConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**FastZammadSystemInsertRequest**](FastZammadSystemInsertRequest.md)|  | 

### Return type

[**OperationStatusGZammadSystem**](OperationStatusGZammadSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findZammadEndpointByCode"></a>
# **findZammadEndpointByCode**
> GZammadProjectEndpoint findZammadEndpointByCode(code)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSystemsControllerApi();
let code = "code_example"; // String | 

apiInstance.findZammadEndpointByCode(code).then((data) => {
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

[**GZammadProjectEndpoint**](GZammadProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findZammadEndpointsByProject"></a>
# **findZammadEndpointsByProject**
> [GZammadProjectEndpoint] findZammadEndpointsByProject(parentProjectCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSystemsControllerApi();
let parentProjectCode = "parentProjectCode_example"; // String | 

apiInstance.findZammadEndpointsByProject(parentProjectCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **parentProjectCode** | **String**|  | 

### Return type

[**[GZammadProjectEndpoint]**](GZammadProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findZammadEndpointsByQbe"></a>
# **findZammadEndpointsByQbe**
> [GZammadProjectEndpoint] findZammadEndpointsByQbe(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSystemsControllerApi();
let body = new GeboAiClient.GZammadProjectEndpoint(); // GZammadProjectEndpoint | 

apiInstance.findZammadEndpointsByQbe(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GZammadProjectEndpoint**](GZammadProjectEndpoint.md)|  | 

### Return type

[**[GZammadProjectEndpoint]**](GZammadProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findZammadSystemByCode"></a>
# **findZammadSystemByCode**
> GZammadSystem findZammadSystemByCode(code)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSystemsControllerApi();
let code = "code_example"; // String | 

apiInstance.findZammadSystemByCode(code).then((data) => {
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

[**GZammadSystem**](GZammadSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getZammadSystemType"></a>
# **getZammadSystemType**
> GContentManagementSystemType getZammadSystemType()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSystemsControllerApi();
apiInstance.getZammadSystemType().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**GContentManagementSystemType**](GContentManagementSystemType.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getZammadSystems"></a>
# **getZammadSystems**
> [GZammadSystem] getZammadSystems()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSystemsControllerApi();
apiInstance.getZammadSystems().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GZammadSystem]**](GZammadSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="insertZammadEndpoint"></a>
# **insertZammadEndpoint**
> GZammadProjectEndpoint insertZammadEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSystemsControllerApi();
let body = new GeboAiClient.GZammadProjectEndpoint(); // GZammadProjectEndpoint | 

apiInstance.insertZammadEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GZammadProjectEndpoint**](GZammadProjectEndpoint.md)|  | 

### Return type

[**GZammadProjectEndpoint**](GZammadProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertZammadSystem"></a>
# **insertZammadSystem**
> OperationStatusGZammadSystem insertZammadSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSystemsControllerApi();
let body = new GeboAiClient.GZammadSystem(); // GZammadSystem | 

apiInstance.insertZammadSystem(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GZammadSystem**](GZammadSystem.md)|  | 

### Return type

[**OperationStatusGZammadSystem**](OperationStatusGZammadSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="publishZammadEndpoint"></a>
# **publishZammadEndpoint**
> OperationStatusGJobStatus publishZammadEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSystemsControllerApi();
let body = new GeboAiClient.GZammadProjectEndpoint(); // GZammadProjectEndpoint | 

apiInstance.publishZammadEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GZammadProjectEndpoint**](GZammadProjectEndpoint.md)|  | 

### Return type

[**OperationStatusGJobStatus**](OperationStatusGJobStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="testZammadSystem"></a>
# **testZammadSystem**
> OperationStatusGZammadSystem testZammadSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSystemsControllerApi();
let body = new GeboAiClient.GZammadSystem(); // GZammadSystem | 

apiInstance.testZammadSystem(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GZammadSystem**](GZammadSystem.md)|  | 

### Return type

[**OperationStatusGZammadSystem**](OperationStatusGZammadSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateZammadEndpoint"></a>
# **updateZammadEndpoint**
> GZammadProjectEndpoint updateZammadEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSystemsControllerApi();
let body = new GeboAiClient.GZammadProjectEndpoint(); // GZammadProjectEndpoint | 

apiInstance.updateZammadEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GZammadProjectEndpoint**](GZammadProjectEndpoint.md)|  | 

### Return type

[**GZammadProjectEndpoint**](GZammadProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateZammadSystem"></a>
# **updateZammadSystem**
> OperationStatusGZammadSystem updateZammadSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSystemsControllerApi();
let body = new GeboAiClient.GZammadSystem(); // GZammadSystem | 

apiInstance.updateZammadSystem(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GZammadSystem**](GZammadSystem.md)|  | 

### Return type

[**OperationStatusGZammadSystem**](OperationStatusGZammadSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

