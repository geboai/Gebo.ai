# GeboAiClient.RedmineSystemsControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**deleteRedmineEndpoint**](RedmineSystemsControllerApi.md#deleteRedmineEndpoint) | **POST** /api/admin/RedmineSystemsController/deleteRedmineEndpoint | 
[**deleteRedmineSystem**](RedmineSystemsControllerApi.md#deleteRedmineSystem) | **POST** /api/admin/RedmineSystemsController/deleteRedmineSystem | 
[**fastRedmineConfig**](RedmineSystemsControllerApi.md#fastRedmineConfig) | **POST** /api/admin/RedmineSystemsController/fastRedmineConfig | 
[**findRedmineEndpointByCode**](RedmineSystemsControllerApi.md#findRedmineEndpointByCode) | **GET** /api/admin/RedmineSystemsController/findRedmineEndpointByCode | 
[**findRedmineEndpointsByProject**](RedmineSystemsControllerApi.md#findRedmineEndpointsByProject) | **GET** /api/admin/RedmineSystemsController/findRedmineEndpointsByProject | 
[**findRedmineEndpointsByQbe**](RedmineSystemsControllerApi.md#findRedmineEndpointsByQbe) | **POST** /api/admin/RedmineSystemsController/findRedmineEndpointsByQbe | 
[**findRedmineSystemByCode**](RedmineSystemsControllerApi.md#findRedmineSystemByCode) | **GET** /api/admin/RedmineSystemsController/findRedmineSystemByCode | 
[**getRedmineSystemType**](RedmineSystemsControllerApi.md#getRedmineSystemType) | **GET** /api/admin/RedmineSystemsController/getRedmineSystemType | 
[**getRedmineSystems**](RedmineSystemsControllerApi.md#getRedmineSystems) | **GET** /api/admin/RedmineSystemsController/getRedmineSystems | 
[**insertRedmineEndpoint**](RedmineSystemsControllerApi.md#insertRedmineEndpoint) | **POST** /api/admin/RedmineSystemsController/insertRedmineEndpoint | 
[**insertRedmineSystem**](RedmineSystemsControllerApi.md#insertRedmineSystem) | **POST** /api/admin/RedmineSystemsController/insertRedmineSystem | 
[**publishRedmineEndpoint**](RedmineSystemsControllerApi.md#publishRedmineEndpoint) | **POST** /api/admin/RedmineSystemsController/publishRedmineEndpoint | 
[**testRedmineSystem**](RedmineSystemsControllerApi.md#testRedmineSystem) | **POST** /api/admin/RedmineSystemsController/testRedmineSystem | 
[**updateRedmineEndpoint**](RedmineSystemsControllerApi.md#updateRedmineEndpoint) | **POST** /api/admin/RedmineSystemsController/updateRedmineEndpoint | 
[**updateRedmineSystem**](RedmineSystemsControllerApi.md#updateRedmineSystem) | **POST** /api/admin/RedmineSystemsController/updateRedmineSystem | 

<a name="deleteRedmineEndpoint"></a>
# **deleteRedmineEndpoint**
> deleteRedmineEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSystemsControllerApi();
let body = new GeboAiClient.GRedmineProjectEndpoint(); // GRedmineProjectEndpoint | 

apiInstance.deleteRedmineEndpoint(body).then(() => {
  console.log('API called successfully.');
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GRedmineProjectEndpoint**](GRedmineProjectEndpoint.md)|  | 

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: Not defined

<a name="deleteRedmineSystem"></a>
# **deleteRedmineSystem**
> deleteRedmineSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSystemsControllerApi();
let body = new GeboAiClient.GRedmineSystem(); // GRedmineSystem | 

apiInstance.deleteRedmineSystem(body).then(() => {
  console.log('API called successfully.');
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GRedmineSystem**](GRedmineSystem.md)|  | 

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: Not defined

<a name="fastRedmineConfig"></a>
# **fastRedmineConfig**
> OperationStatusGRedmineSystem fastRedmineConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSystemsControllerApi();
let body = new GeboAiClient.FastRedmineSystemInsertRequest(); // FastRedmineSystemInsertRequest | 

apiInstance.fastRedmineConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**FastRedmineSystemInsertRequest**](FastRedmineSystemInsertRequest.md)|  | 

### Return type

[**OperationStatusGRedmineSystem**](OperationStatusGRedmineSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findRedmineEndpointByCode"></a>
# **findRedmineEndpointByCode**
> GRedmineProjectEndpoint findRedmineEndpointByCode(code)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSystemsControllerApi();
let code = "code_example"; // String | 

apiInstance.findRedmineEndpointByCode(code).then((data) => {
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

[**GRedmineProjectEndpoint**](GRedmineProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findRedmineEndpointsByProject"></a>
# **findRedmineEndpointsByProject**
> [GRedmineProjectEndpoint] findRedmineEndpointsByProject(parentProjectCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSystemsControllerApi();
let parentProjectCode = "parentProjectCode_example"; // String | 

apiInstance.findRedmineEndpointsByProject(parentProjectCode).then((data) => {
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

[**[GRedmineProjectEndpoint]**](GRedmineProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findRedmineEndpointsByQbe"></a>
# **findRedmineEndpointsByQbe**
> [GRedmineProjectEndpoint] findRedmineEndpointsByQbe(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSystemsControllerApi();
let body = new GeboAiClient.GRedmineProjectEndpoint(); // GRedmineProjectEndpoint | 

apiInstance.findRedmineEndpointsByQbe(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GRedmineProjectEndpoint**](GRedmineProjectEndpoint.md)|  | 

### Return type

[**[GRedmineProjectEndpoint]**](GRedmineProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findRedmineSystemByCode"></a>
# **findRedmineSystemByCode**
> GRedmineSystem findRedmineSystemByCode(code)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSystemsControllerApi();
let code = "code_example"; // String | 

apiInstance.findRedmineSystemByCode(code).then((data) => {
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

[**GRedmineSystem**](GRedmineSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getRedmineSystemType"></a>
# **getRedmineSystemType**
> GContentManagementSystemType getRedmineSystemType()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSystemsControllerApi();
apiInstance.getRedmineSystemType().then((data) => {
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

<a name="getRedmineSystems"></a>
# **getRedmineSystems**
> [GRedmineSystem] getRedmineSystems()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSystemsControllerApi();
apiInstance.getRedmineSystems().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GRedmineSystem]**](GRedmineSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="insertRedmineEndpoint"></a>
# **insertRedmineEndpoint**
> GRedmineProjectEndpoint insertRedmineEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSystemsControllerApi();
let body = new GeboAiClient.GRedmineProjectEndpoint(); // GRedmineProjectEndpoint | 

apiInstance.insertRedmineEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GRedmineProjectEndpoint**](GRedmineProjectEndpoint.md)|  | 

### Return type

[**GRedmineProjectEndpoint**](GRedmineProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertRedmineSystem"></a>
# **insertRedmineSystem**
> OperationStatusGRedmineSystem insertRedmineSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSystemsControllerApi();
let body = new GeboAiClient.GRedmineSystem(); // GRedmineSystem | 

apiInstance.insertRedmineSystem(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GRedmineSystem**](GRedmineSystem.md)|  | 

### Return type

[**OperationStatusGRedmineSystem**](OperationStatusGRedmineSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="publishRedmineEndpoint"></a>
# **publishRedmineEndpoint**
> OperationStatusGJobStatus publishRedmineEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSystemsControllerApi();
let body = new GeboAiClient.GRedmineProjectEndpoint(); // GRedmineProjectEndpoint | 

apiInstance.publishRedmineEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GRedmineProjectEndpoint**](GRedmineProjectEndpoint.md)|  | 

### Return type

[**OperationStatusGJobStatus**](OperationStatusGJobStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="testRedmineSystem"></a>
# **testRedmineSystem**
> OperationStatusGRedmineSystem testRedmineSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSystemsControllerApi();
let body = new GeboAiClient.GRedmineSystem(); // GRedmineSystem | 

apiInstance.testRedmineSystem(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GRedmineSystem**](GRedmineSystem.md)|  | 

### Return type

[**OperationStatusGRedmineSystem**](OperationStatusGRedmineSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateRedmineEndpoint"></a>
# **updateRedmineEndpoint**
> GRedmineProjectEndpoint updateRedmineEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSystemsControllerApi();
let body = new GeboAiClient.GRedmineProjectEndpoint(); // GRedmineProjectEndpoint | 

apiInstance.updateRedmineEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GRedmineProjectEndpoint**](GRedmineProjectEndpoint.md)|  | 

### Return type

[**GRedmineProjectEndpoint**](GRedmineProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateRedmineSystem"></a>
# **updateRedmineSystem**
> OperationStatusGRedmineSystem updateRedmineSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSystemsControllerApi();
let body = new GeboAiClient.GRedmineSystem(); // GRedmineSystem | 

apiInstance.updateRedmineSystem(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GRedmineSystem**](GRedmineSystem.md)|  | 

### Return type

[**OperationStatusGRedmineSystem**](OperationStatusGRedmineSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

