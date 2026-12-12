# GeboAiClient.OpenProjectSystemsControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteOpenProjectEndpoint**](OpenProjectSystemsControllerApi.md#deleteOpenProjectEndpoint) | **POST** /api/admin/OpenProjectSystemsController/deleteOpenProjectEndpoint | 
[**deleteOpenProjectSystem**](OpenProjectSystemsControllerApi.md#deleteOpenProjectSystem) | **POST** /api/admin/OpenProjectSystemsController/deleteOpenProjectSystem | 
[**fastOpenProjectConfig**](OpenProjectSystemsControllerApi.md#fastOpenProjectConfig) | **POST** /api/admin/OpenProjectSystemsController/fastOpenProjectConfig | 
[**findOpenProjectEndpointByCode**](OpenProjectSystemsControllerApi.md#findOpenProjectEndpointByCode) | **GET** /api/admin/OpenProjectSystemsController/findOpenProjectEndpointByCode | 
[**findOpenProjectEndpointsByProject**](OpenProjectSystemsControllerApi.md#findOpenProjectEndpointsByProject) | **GET** /api/admin/OpenProjectSystemsController/findOpenProjectEndpointsByProject | 
[**findOpenProjectEndpointsByQbe**](OpenProjectSystemsControllerApi.md#findOpenProjectEndpointsByQbe) | **POST** /api/admin/OpenProjectSystemsController/findOpenProjectEndpointsByQbe | 
[**findOpenProjectSystemByCode**](OpenProjectSystemsControllerApi.md#findOpenProjectSystemByCode) | **GET** /api/admin/OpenProjectSystemsController/findOpenProjectSystemByCode | 
[**getOpenProjectSystemType**](OpenProjectSystemsControllerApi.md#getOpenProjectSystemType) | **GET** /api/admin/OpenProjectSystemsController/getOpenProjectSystemType | 
[**getOpenProjectSystems**](OpenProjectSystemsControllerApi.md#getOpenProjectSystems) | **GET** /api/admin/OpenProjectSystemsController/getOpenProjectSystems | 
[**insertOpenProjectEndpoint**](OpenProjectSystemsControllerApi.md#insertOpenProjectEndpoint) | **POST** /api/admin/OpenProjectSystemsController/insertOpenProjectEndpoint | 
[**insertOpenProjectSystem**](OpenProjectSystemsControllerApi.md#insertOpenProjectSystem) | **POST** /api/admin/OpenProjectSystemsController/insertOpenProjectSystem | 
[**publishOpenProjectEndpoint**](OpenProjectSystemsControllerApi.md#publishOpenProjectEndpoint) | **POST** /api/admin/OpenProjectSystemsController/publishOpenProjectEndpoint | 
[**testOpenProjectSystem**](OpenProjectSystemsControllerApi.md#testOpenProjectSystem) | **POST** /api/admin/OpenProjectSystemsController/testOpenProjectSystem | 
[**updateOpenProjectEndpoint**](OpenProjectSystemsControllerApi.md#updateOpenProjectEndpoint) | **POST** /api/admin/OpenProjectSystemsController/updateOpenProjectEndpoint | 
[**updateOpenProjectSystem**](OpenProjectSystemsControllerApi.md#updateOpenProjectSystem) | **POST** /api/admin/OpenProjectSystemsController/updateOpenProjectSystem | 

<a name="deleteOpenProjectEndpoint"></a>
# **deleteOpenProjectEndpoint**
> deleteOpenProjectEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSystemsControllerApi();
let body = new GeboAiClient.GOpenProjectProjectEndpoint(); // GOpenProjectProjectEndpoint | 

apiInstance.deleteOpenProjectEndpoint(body).then(() => {
  console.log('API called successfully.');
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GOpenProjectProjectEndpoint**](GOpenProjectProjectEndpoint.md)|  | 

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: Not defined

<a name="deleteOpenProjectSystem"></a>
# **deleteOpenProjectSystem**
> deleteOpenProjectSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSystemsControllerApi();
let body = new GeboAiClient.GOpenProjectSystem(); // GOpenProjectSystem | 

apiInstance.deleteOpenProjectSystem(body).then(() => {
  console.log('API called successfully.');
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GOpenProjectSystem**](GOpenProjectSystem.md)|  | 

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: Not defined

<a name="fastOpenProjectConfig"></a>
# **fastOpenProjectConfig**
> OperationStatusGOpenProjectSystem fastOpenProjectConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSystemsControllerApi();
let body = new GeboAiClient.FastOpenProjectSystemInsertRequest(); // FastOpenProjectSystemInsertRequest | 

apiInstance.fastOpenProjectConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**FastOpenProjectSystemInsertRequest**](FastOpenProjectSystemInsertRequest.md)|  | 

### Return type

[**OperationStatusGOpenProjectSystem**](OperationStatusGOpenProjectSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findOpenProjectEndpointByCode"></a>
# **findOpenProjectEndpointByCode**
> GOpenProjectProjectEndpoint findOpenProjectEndpointByCode(code)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSystemsControllerApi();
let code = "code_example"; // String | 

apiInstance.findOpenProjectEndpointByCode(code).then((data) => {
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

[**GOpenProjectProjectEndpoint**](GOpenProjectProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findOpenProjectEndpointsByProject"></a>
# **findOpenProjectEndpointsByProject**
> [GOpenProjectProjectEndpoint] findOpenProjectEndpointsByProject(parentProjectCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSystemsControllerApi();
let parentProjectCode = "parentProjectCode_example"; // String | 

apiInstance.findOpenProjectEndpointsByProject(parentProjectCode).then((data) => {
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

[**[GOpenProjectProjectEndpoint]**](GOpenProjectProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findOpenProjectEndpointsByQbe"></a>
# **findOpenProjectEndpointsByQbe**
> [GOpenProjectProjectEndpoint] findOpenProjectEndpointsByQbe(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSystemsControllerApi();
let body = new GeboAiClient.GOpenProjectProjectEndpoint(); // GOpenProjectProjectEndpoint | 

apiInstance.findOpenProjectEndpointsByQbe(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GOpenProjectProjectEndpoint**](GOpenProjectProjectEndpoint.md)|  | 

### Return type

[**[GOpenProjectProjectEndpoint]**](GOpenProjectProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findOpenProjectSystemByCode"></a>
# **findOpenProjectSystemByCode**
> GOpenProjectSystem findOpenProjectSystemByCode(code)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSystemsControllerApi();
let code = "code_example"; // String | 

apiInstance.findOpenProjectSystemByCode(code).then((data) => {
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

[**GOpenProjectSystem**](GOpenProjectSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getOpenProjectSystemType"></a>
# **getOpenProjectSystemType**
> GContentManagementSystemType getOpenProjectSystemType()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSystemsControllerApi();
apiInstance.getOpenProjectSystemType().then((data) => {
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

<a name="getOpenProjectSystems"></a>
# **getOpenProjectSystems**
> [GOpenProjectSystem] getOpenProjectSystems()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSystemsControllerApi();
apiInstance.getOpenProjectSystems().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GOpenProjectSystem]**](GOpenProjectSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="insertOpenProjectEndpoint"></a>
# **insertOpenProjectEndpoint**
> GOpenProjectProjectEndpoint insertOpenProjectEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSystemsControllerApi();
let body = new GeboAiClient.GOpenProjectProjectEndpoint(); // GOpenProjectProjectEndpoint | 

apiInstance.insertOpenProjectEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GOpenProjectProjectEndpoint**](GOpenProjectProjectEndpoint.md)|  | 

### Return type

[**GOpenProjectProjectEndpoint**](GOpenProjectProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertOpenProjectSystem"></a>
# **insertOpenProjectSystem**
> OperationStatusGOpenProjectSystem insertOpenProjectSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSystemsControllerApi();
let body = new GeboAiClient.GOpenProjectSystem(); // GOpenProjectSystem | 

apiInstance.insertOpenProjectSystem(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GOpenProjectSystem**](GOpenProjectSystem.md)|  | 

### Return type

[**OperationStatusGOpenProjectSystem**](OperationStatusGOpenProjectSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="publishOpenProjectEndpoint"></a>
# **publishOpenProjectEndpoint**
> OperationStatusGJobStatus publishOpenProjectEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSystemsControllerApi();
let body = new GeboAiClient.GOpenProjectProjectEndpoint(); // GOpenProjectProjectEndpoint | 

apiInstance.publishOpenProjectEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GOpenProjectProjectEndpoint**](GOpenProjectProjectEndpoint.md)|  | 

### Return type

[**OperationStatusGJobStatus**](OperationStatusGJobStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="testOpenProjectSystem"></a>
# **testOpenProjectSystem**
> OperationStatusGOpenProjectSystem testOpenProjectSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSystemsControllerApi();
let body = new GeboAiClient.GOpenProjectSystem(); // GOpenProjectSystem | 

apiInstance.testOpenProjectSystem(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GOpenProjectSystem**](GOpenProjectSystem.md)|  | 

### Return type

[**OperationStatusGOpenProjectSystem**](OperationStatusGOpenProjectSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateOpenProjectEndpoint"></a>
# **updateOpenProjectEndpoint**
> GOpenProjectProjectEndpoint updateOpenProjectEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSystemsControllerApi();
let body = new GeboAiClient.GOpenProjectProjectEndpoint(); // GOpenProjectProjectEndpoint | 

apiInstance.updateOpenProjectEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GOpenProjectProjectEndpoint**](GOpenProjectProjectEndpoint.md)|  | 

### Return type

[**GOpenProjectProjectEndpoint**](GOpenProjectProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateOpenProjectSystem"></a>
# **updateOpenProjectSystem**
> OperationStatusGOpenProjectSystem updateOpenProjectSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSystemsControllerApi();
let body = new GeboAiClient.GOpenProjectSystem(); // GOpenProjectSystem | 

apiInstance.updateOpenProjectSystem(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GOpenProjectSystem**](GOpenProjectSystem.md)|  | 

### Return type

[**OperationStatusGOpenProjectSystem**](OperationStatusGOpenProjectSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

