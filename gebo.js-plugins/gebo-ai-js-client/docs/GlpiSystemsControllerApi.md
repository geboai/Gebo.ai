# GeboAiClient.GlpiSystemsControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteGlpiEndpoint**](GlpiSystemsControllerApi.md#deleteGlpiEndpoint) | **POST** /api/admin/GlpiSystemsController/deleteGlpiEndpoint | 
[**deleteGlpiSystem**](GlpiSystemsControllerApi.md#deleteGlpiSystem) | **POST** /api/admin/GlpiSystemsController/deleteGlpiSystem | 
[**fastGlpiConfig**](GlpiSystemsControllerApi.md#fastGlpiConfig) | **POST** /api/admin/GlpiSystemsController/fastGlpiConfig | 
[**findGlpiEndpointsByCode**](GlpiSystemsControllerApi.md#findGlpiEndpointsByCode) | **GET** /api/admin/GlpiSystemsController/findGlpiEndpointsByCode | 
[**findGlpiEndpointsByProject**](GlpiSystemsControllerApi.md#findGlpiEndpointsByProject) | **GET** /api/admin/GlpiSystemsController/findGlpiEndpointsByProject | 
[**findGlpiEndpointsByQbe**](GlpiSystemsControllerApi.md#findGlpiEndpointsByQbe) | **POST** /api/admin/GlpiSystemsController/findGlpiEndpointsByQbe | 
[**findGlpiSystemByCode**](GlpiSystemsControllerApi.md#findGlpiSystemByCode) | **GET** /api/admin/GlpiSystemsController/findGlpiSystemByCode | 
[**getGlpiSystemType**](GlpiSystemsControllerApi.md#getGlpiSystemType) | **GET** /api/admin/GlpiSystemsController/getGlpiSystemType | 
[**getGlpiSystems**](GlpiSystemsControllerApi.md#getGlpiSystems) | **GET** /api/admin/GlpiSystemsController/getGlpiSystems | 
[**insertGlpiEndpoint**](GlpiSystemsControllerApi.md#insertGlpiEndpoint) | **POST** /api/admin/GlpiSystemsController/insertGlpiEndpoint | 
[**insertGlpiSystem**](GlpiSystemsControllerApi.md#insertGlpiSystem) | **POST** /api/admin/GlpiSystemsController/insertGlpiSystem | 
[**publishGlpiEndpoint**](GlpiSystemsControllerApi.md#publishGlpiEndpoint) | **POST** /api/admin/GlpiSystemsController/publishGlpiEndpoint | 
[**testGlpiSystem**](GlpiSystemsControllerApi.md#testGlpiSystem) | **POST** /api/admin/GlpiSystemsController/testGlpiSystem | 
[**updateGlpiEndpoint**](GlpiSystemsControllerApi.md#updateGlpiEndpoint) | **POST** /api/admin/GlpiSystemsController/updateGlpiEndpoint | 
[**updateGlpiSystem**](GlpiSystemsControllerApi.md#updateGlpiSystem) | **POST** /api/admin/GlpiSystemsController/updateGlpiSystem | 

<a name="deleteGlpiEndpoint"></a>
# **deleteGlpiEndpoint**
> deleteGlpiEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSystemsControllerApi();
let body = new GeboAiClient.GGlpiProjectEndpoint(); // GGlpiProjectEndpoint | 

apiInstance.deleteGlpiEndpoint(body).then(() => {
  console.log('API called successfully.');
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGlpiProjectEndpoint**](GGlpiProjectEndpoint.md)|  | 

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: Not defined

<a name="deleteGlpiSystem"></a>
# **deleteGlpiSystem**
> deleteGlpiSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSystemsControllerApi();
let body = new GeboAiClient.GGlpiSystem(); // GGlpiSystem | 

apiInstance.deleteGlpiSystem(body).then(() => {
  console.log('API called successfully.');
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGlpiSystem**](GGlpiSystem.md)|  | 

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: Not defined

<a name="fastGlpiConfig"></a>
# **fastGlpiConfig**
> OperationStatusGGlpiSystem fastGlpiConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSystemsControllerApi();
let body = new GeboAiClient.FastGlpiSystemInsertRequest(); // FastGlpiSystemInsertRequest | 

apiInstance.fastGlpiConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**FastGlpiSystemInsertRequest**](FastGlpiSystemInsertRequest.md)|  | 

### Return type

[**OperationStatusGGlpiSystem**](OperationStatusGGlpiSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findGlpiEndpointsByCode"></a>
# **findGlpiEndpointsByCode**
> GGlpiProjectEndpoint findGlpiEndpointsByCode(code)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSystemsControllerApi();
let code = "code_example"; // String | 

apiInstance.findGlpiEndpointsByCode(code).then((data) => {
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

[**GGlpiProjectEndpoint**](GGlpiProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findGlpiEndpointsByProject"></a>
# **findGlpiEndpointsByProject**
> [GGlpiProjectEndpoint] findGlpiEndpointsByProject(parentProjectCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSystemsControllerApi();
let parentProjectCode = "parentProjectCode_example"; // String | 

apiInstance.findGlpiEndpointsByProject(parentProjectCode).then((data) => {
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

[**[GGlpiProjectEndpoint]**](GGlpiProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findGlpiEndpointsByQbe"></a>
# **findGlpiEndpointsByQbe**
> [GGlpiProjectEndpoint] findGlpiEndpointsByQbe(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSystemsControllerApi();
let body = new GeboAiClient.GGlpiProjectEndpoint(); // GGlpiProjectEndpoint | 

apiInstance.findGlpiEndpointsByQbe(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGlpiProjectEndpoint**](GGlpiProjectEndpoint.md)|  | 

### Return type

[**[GGlpiProjectEndpoint]**](GGlpiProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findGlpiSystemByCode"></a>
# **findGlpiSystemByCode**
> GGlpiSystem findGlpiSystemByCode(code)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSystemsControllerApi();
let code = "code_example"; // String | 

apiInstance.findGlpiSystemByCode(code).then((data) => {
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

[**GGlpiSystem**](GGlpiSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getGlpiSystemType"></a>
# **getGlpiSystemType**
> GContentManagementSystemType getGlpiSystemType()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSystemsControllerApi();
apiInstance.getGlpiSystemType().then((data) => {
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

<a name="getGlpiSystems"></a>
# **getGlpiSystems**
> [GGlpiSystem] getGlpiSystems()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSystemsControllerApi();
apiInstance.getGlpiSystems().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GGlpiSystem]**](GGlpiSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="insertGlpiEndpoint"></a>
# **insertGlpiEndpoint**
> GGlpiProjectEndpoint insertGlpiEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSystemsControllerApi();
let body = new GeboAiClient.GGlpiProjectEndpoint(); // GGlpiProjectEndpoint | 

apiInstance.insertGlpiEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGlpiProjectEndpoint**](GGlpiProjectEndpoint.md)|  | 

### Return type

[**GGlpiProjectEndpoint**](GGlpiProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertGlpiSystem"></a>
# **insertGlpiSystem**
> OperationStatusGGlpiSystem insertGlpiSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSystemsControllerApi();
let body = new GeboAiClient.GGlpiSystem(); // GGlpiSystem | 

apiInstance.insertGlpiSystem(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGlpiSystem**](GGlpiSystem.md)|  | 

### Return type

[**OperationStatusGGlpiSystem**](OperationStatusGGlpiSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="publishGlpiEndpoint"></a>
# **publishGlpiEndpoint**
> OperationStatusGJobStatus publishGlpiEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSystemsControllerApi();
let body = new GeboAiClient.GGlpiProjectEndpoint(); // GGlpiProjectEndpoint | 

apiInstance.publishGlpiEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGlpiProjectEndpoint**](GGlpiProjectEndpoint.md)|  | 

### Return type

[**OperationStatusGJobStatus**](OperationStatusGJobStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="testGlpiSystem"></a>
# **testGlpiSystem**
> OperationStatusGGlpiSystem testGlpiSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSystemsControllerApi();
let body = new GeboAiClient.GGlpiSystem(); // GGlpiSystem | 

apiInstance.testGlpiSystem(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGlpiSystem**](GGlpiSystem.md)|  | 

### Return type

[**OperationStatusGGlpiSystem**](OperationStatusGGlpiSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateGlpiEndpoint"></a>
# **updateGlpiEndpoint**
> GGlpiProjectEndpoint updateGlpiEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSystemsControllerApi();
let body = new GeboAiClient.GGlpiProjectEndpoint(); // GGlpiProjectEndpoint | 

apiInstance.updateGlpiEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGlpiProjectEndpoint**](GGlpiProjectEndpoint.md)|  | 

### Return type

[**GGlpiProjectEndpoint**](GGlpiProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateGlpiSystem"></a>
# **updateGlpiSystem**
> OperationStatusGGlpiSystem updateGlpiSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSystemsControllerApi();
let body = new GeboAiClient.GGlpiSystem(); // GGlpiSystem | 

apiInstance.updateGlpiSystem(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGlpiSystem**](GGlpiSystem.md)|  | 

### Return type

[**OperationStatusGGlpiSystem**](OperationStatusGGlpiSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

