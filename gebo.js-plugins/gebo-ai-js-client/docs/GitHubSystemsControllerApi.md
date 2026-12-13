# GeboAiClient.GitHubSystemsControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**checkGitHubAddress**](GitHubSystemsControllerApi.md#checkGitHubAddress) | **POST** /api/admin/GitHubSystemsController/checkGitHubAddress | 
[**deleteGitHubEndpoint**](GitHubSystemsControllerApi.md#deleteGitHubEndpoint) | **POST** /api/admin/GitHubSystemsController/deleteGitHubEndpoint | 
[**deleteGitHubSystem**](GitHubSystemsControllerApi.md#deleteGitHubSystem) | **POST** /api/admin/GitHubSystemsController/deleteGitHubSystem | 
[**fastGitHubConfig**](GitHubSystemsControllerApi.md#fastGitHubConfig) | **POST** /api/admin/GitHubSystemsController/fastGitHubConfig | 
[**findGitHubEndpointByCode**](GitHubSystemsControllerApi.md#findGitHubEndpointByCode) | **GET** /api/admin/GitHubSystemsController/findGitHubEndpointByCode | 
[**findGitHubEndpointsByProject**](GitHubSystemsControllerApi.md#findGitHubEndpointsByProject) | **GET** /api/admin/GitHubSystemsController/findGitHubEndpointsByProject | 
[**findGitHubEndpointsByQbe**](GitHubSystemsControllerApi.md#findGitHubEndpointsByQbe) | **POST** /api/admin/GitHubSystemsController/findGitHubEndpointsByQbe | 
[**findGitHubSystemByCode**](GitHubSystemsControllerApi.md#findGitHubSystemByCode) | **GET** /api/admin/GitHubSystemsController/findGitHubSystemByCode | 
[**getGitHubSystemType**](GitHubSystemsControllerApi.md#getGitHubSystemType) | **GET** /api/admin/GitHubSystemsController/getGitHubSystemType | 
[**getGitHubSystems**](GitHubSystemsControllerApi.md#getGitHubSystems) | **GET** /api/admin/GitHubSystemsController/getGitHubSystems | 
[**insertGitHubEndpoint**](GitHubSystemsControllerApi.md#insertGitHubEndpoint) | **POST** /api/admin/GitHubSystemsController/insertGitHubEndpoint | 
[**insertGitHubSystem**](GitHubSystemsControllerApi.md#insertGitHubSystem) | **POST** /api/admin/GitHubSystemsController/insertGitHubSystem | 
[**publishGitHubEndpoint**](GitHubSystemsControllerApi.md#publishGitHubEndpoint) | **POST** /api/admin/GitHubSystemsController/publishGitHubEndpoint | 
[**testGitHubSystem**](GitHubSystemsControllerApi.md#testGitHubSystem) | **POST** /api/admin/GitHubSystemsController/testGitHubSystem | 
[**updateGitHubEndpoint**](GitHubSystemsControllerApi.md#updateGitHubEndpoint) | **POST** /api/admin/GitHubSystemsController/updateGitHubEndpoint | 
[**updateGitHubSystem**](GitHubSystemsControllerApi.md#updateGitHubSystem) | **POST** /api/admin/GitHubSystemsController/updateGitHubSystem | 

<a name="checkGitHubAddress"></a>
# **checkGitHubAddress**
> OperationStatusGitHubAddressCheck checkGitHubAddress(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubSystemsControllerApi();
let body = new GeboAiClient.GitHubAddressCheckRequest(); // GitHubAddressCheckRequest | 

apiInstance.checkGitHubAddress(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GitHubAddressCheckRequest**](GitHubAddressCheckRequest.md)|  | 

### Return type

[**OperationStatusGitHubAddressCheck**](OperationStatusGitHubAddressCheck.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="deleteGitHubEndpoint"></a>
# **deleteGitHubEndpoint**
> deleteGitHubEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubSystemsControllerApi();
let body = new GeboAiClient.GGitHubProjectEndpoint(); // GGitHubProjectEndpoint | 

apiInstance.deleteGitHubEndpoint(body).then(() => {
  console.log('API called successfully.');
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubProjectEndpoint**](GGitHubProjectEndpoint.md)|  | 

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: Not defined

<a name="deleteGitHubSystem"></a>
# **deleteGitHubSystem**
> deleteGitHubSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubSystemsControllerApi();
let body = new GeboAiClient.GGitHubSystem(); // GGitHubSystem | 

apiInstance.deleteGitHubSystem(body).then(() => {
  console.log('API called successfully.');
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubSystem**](GGitHubSystem.md)|  | 

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: Not defined

<a name="fastGitHubConfig"></a>
# **fastGitHubConfig**
> OperationStatusGGitHubSystem fastGitHubConfig(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubSystemsControllerApi();
let body = new GeboAiClient.FastGitHubSystemInsertRequest(); // FastGitHubSystemInsertRequest | 

apiInstance.fastGitHubConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**FastGitHubSystemInsertRequest**](FastGitHubSystemInsertRequest.md)|  | 

### Return type

[**OperationStatusGGitHubSystem**](OperationStatusGGitHubSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findGitHubEndpointByCode"></a>
# **findGitHubEndpointByCode**
> GGitHubProjectEndpoint findGitHubEndpointByCode(code)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubSystemsControllerApi();
let code = "code_example"; // String | 

apiInstance.findGitHubEndpointByCode(code).then((data) => {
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

[**GGitHubProjectEndpoint**](GGitHubProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findGitHubEndpointsByProject"></a>
# **findGitHubEndpointsByProject**
> [GGitHubProjectEndpoint] findGitHubEndpointsByProject(parentProjectCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubSystemsControllerApi();
let parentProjectCode = "parentProjectCode_example"; // String | 

apiInstance.findGitHubEndpointsByProject(parentProjectCode).then((data) => {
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

[**[GGitHubProjectEndpoint]**](GGitHubProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findGitHubEndpointsByQbe"></a>
# **findGitHubEndpointsByQbe**
> [GGitHubProjectEndpoint] findGitHubEndpointsByQbe(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubSystemsControllerApi();
let body = new GeboAiClient.GGitHubProjectEndpoint(); // GGitHubProjectEndpoint | 

apiInstance.findGitHubEndpointsByQbe(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubProjectEndpoint**](GGitHubProjectEndpoint.md)|  | 

### Return type

[**[GGitHubProjectEndpoint]**](GGitHubProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="findGitHubSystemByCode"></a>
# **findGitHubSystemByCode**
> GGitHubSystem findGitHubSystemByCode(code)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubSystemsControllerApi();
let code = "code_example"; // String | 

apiInstance.findGitHubSystemByCode(code).then((data) => {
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

[**GGitHubSystem**](GGitHubSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getGitHubSystemType"></a>
# **getGitHubSystemType**
> GContentManagementSystemType getGitHubSystemType()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubSystemsControllerApi();
apiInstance.getGitHubSystemType().then((data) => {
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

<a name="getGitHubSystems"></a>
# **getGitHubSystems**
> [GGitHubSystem] getGitHubSystems()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubSystemsControllerApi();
apiInstance.getGitHubSystems().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GGitHubSystem]**](GGitHubSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="insertGitHubEndpoint"></a>
# **insertGitHubEndpoint**
> GGitHubProjectEndpoint insertGitHubEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubSystemsControllerApi();
let body = new GeboAiClient.GGitHubProjectEndpoint(); // GGitHubProjectEndpoint | 

apiInstance.insertGitHubEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubProjectEndpoint**](GGitHubProjectEndpoint.md)|  | 

### Return type

[**GGitHubProjectEndpoint**](GGitHubProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertGitHubSystem"></a>
# **insertGitHubSystem**
> OperationStatusGGitHubSystem insertGitHubSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubSystemsControllerApi();
let body = new GeboAiClient.GGitHubSystem(); // GGitHubSystem | 

apiInstance.insertGitHubSystem(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubSystem**](GGitHubSystem.md)|  | 

### Return type

[**OperationStatusGGitHubSystem**](OperationStatusGGitHubSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="publishGitHubEndpoint"></a>
# **publishGitHubEndpoint**
> OperationStatusGJobStatus publishGitHubEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubSystemsControllerApi();
let body = new GeboAiClient.GGitHubProjectEndpoint(); // GGitHubProjectEndpoint | 

apiInstance.publishGitHubEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubProjectEndpoint**](GGitHubProjectEndpoint.md)|  | 

### Return type

[**OperationStatusGJobStatus**](OperationStatusGJobStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="testGitHubSystem"></a>
# **testGitHubSystem**
> OperationStatusGGitHubSystem testGitHubSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubSystemsControllerApi();
let body = new GeboAiClient.GGitHubSystem(); // GGitHubSystem | 

apiInstance.testGitHubSystem(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubSystem**](GGitHubSystem.md)|  | 

### Return type

[**OperationStatusGGitHubSystem**](OperationStatusGGitHubSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateGitHubEndpoint"></a>
# **updateGitHubEndpoint**
> GGitHubProjectEndpoint updateGitHubEndpoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubSystemsControllerApi();
let body = new GeboAiClient.GGitHubProjectEndpoint(); // GGitHubProjectEndpoint | 

apiInstance.updateGitHubEndpoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubProjectEndpoint**](GGitHubProjectEndpoint.md)|  | 

### Return type

[**GGitHubProjectEndpoint**](GGitHubProjectEndpoint.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateGitHubSystem"></a>
# **updateGitHubSystem**
> OperationStatusGGitHubSystem updateGitHubSystem(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubSystemsControllerApi();
let body = new GeboAiClient.GGitHubSystem(); // GGitHubSystem | 

apiInstance.updateGitHubSystem(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GGitHubSystem**](GGitHubSystem.md)|  | 

### Return type

[**OperationStatusGGitHubSystem**](OperationStatusGGitHubSystem.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

