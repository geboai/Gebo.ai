# BrainClient.GeboAdminPromptsControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**copyPromptConfig**](GeboAdminPromptsControllerApi.md#copyPromptConfig) | **POST** /api/admin/GeboAdminPromptsController/copyPromptConfig | 
[**deletePromptConfig**](GeboAdminPromptsControllerApi.md#deletePromptConfig) | **POST** /api/admin/GeboAdminPromptsController/deletePromptConfig | 
[**findGPromptUseInfoByUseCode**](GeboAdminPromptsControllerApi.md#findGPromptUseInfoByUseCode) | **GET** /api/admin/GeboAdminPromptsController/findGPromptUseInfoByUseCode | 
[**findPromptConfigByAgentId**](GeboAdminPromptsControllerApi.md#findPromptConfigByAgentId) | **GET** /api/admin/GeboAdminPromptsController/findPromptConfigByAgentId | 
[**findPromptConfigByCode**](GeboAdminPromptsControllerApi.md#findPromptConfigByCode) | **GET** /api/admin/GeboAdminPromptsController/findPromptConfigByCode | 
[**getAllPromptConfigsLightList**](GeboAdminPromptsControllerApi.md#getAllPromptConfigsLightList) | **GET** /api/admin/GeboAdminPromptsController/getAllPromptConfigsLightList | 
[**getAllowedPromptPlaceholders**](GeboAdminPromptsControllerApi.md#getAllowedPromptPlaceholders) | **GET** /api/admin/GeboAdminPromptsController/getAllowedPromptPlaceholders | 
[**getKnownPromptPlaceholders**](GeboAdminPromptsControllerApi.md#getKnownPromptPlaceholders) | **GET** /api/admin/GeboAdminPromptsController/getKnownPromptPlaceholders | 
[**getPromptCategories**](GeboAdminPromptsControllerApi.md#getPromptCategories) | **GET** /api/admin/GeboAdminPromptsController/getPromptCategories | 
[**getPromptConfigByFilter**](GeboAdminPromptsControllerApi.md#getPromptConfigByFilter) | **POST** /api/admin/GeboAdminPromptsController/getPromptConfigByFilter | 
[**insertPromptConfig**](GeboAdminPromptsControllerApi.md#insertPromptConfig) | **POST** /api/admin/GeboAdminPromptsController/insertPromptConfig | 
[**isPromptTemplateEditingEnabled**](GeboAdminPromptsControllerApi.md#isPromptTemplateEditingEnabled) | **GET** /api/admin/GeboAdminPromptsController/isPromptTemplateEditingEnabled | 
[**updatePromptConfig**](GeboAdminPromptsControllerApi.md#updatePromptConfig) | **POST** /api/admin/GeboAdminPromptsController/updatePromptConfig | 

<a name="copyPromptConfig"></a>
# **copyPromptConfig**
> OperationStatusGPromptTemplateConfig copyPromptConfig(code, promptUse)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminPromptsControllerApi();
let code = "code_example"; // String | 
let promptUse = "promptUse_example"; // String | 

apiInstance.copyPromptConfig(code, promptUse).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **code** | **String**|  | 
 **promptUse** | **String**|  | 

### Return type

[**OperationStatusGPromptTemplateConfig**](OperationStatusGPromptTemplateConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="deletePromptConfig"></a>
# **deletePromptConfig**
> deletePromptConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminPromptsControllerApi();
let body = new BrainClient.GPromptTemplateConfig(); // GPromptTemplateConfig | 

apiInstance.deletePromptConfig(body).then(() => {
  console.log('API called successfully.');
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GPromptTemplateConfig**](GPromptTemplateConfig.md)|  | 

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: Not defined

<a name="findGPromptUseInfoByUseCode"></a>
# **findGPromptUseInfoByUseCode**
> GPromptUseInfo findGPromptUseInfoByUseCode(useCode)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminPromptsControllerApi();
let useCode = "useCode_example"; // String | 

apiInstance.findGPromptUseInfoByUseCode(useCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **useCode** | **String**|  | 

### Return type

[**GPromptUseInfo**](GPromptUseInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findPromptConfigByAgentId"></a>
# **findPromptConfigByAgentId**
> [GPromptTemplateConfig] findPromptConfigByAgentId(agentId)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminPromptsControllerApi();
let agentId = "agentId_example"; // String | 

apiInstance.findPromptConfigByAgentId(agentId).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **agentId** | **String**|  | 

### Return type

[**[GPromptTemplateConfig]**](GPromptTemplateConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="findPromptConfigByCode"></a>
# **findPromptConfigByCode**
> GPromptTemplateConfig findPromptConfigByCode(code)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminPromptsControllerApi();
let code = "code_example"; // String | 

apiInstance.findPromptConfigByCode(code).then((data) => {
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

[**GPromptTemplateConfig**](GPromptTemplateConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getAllPromptConfigsLightList"></a>
# **getAllPromptConfigsLightList**
> [GPromptTemplateLightView] getAllPromptConfigsLightList()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminPromptsControllerApi();
apiInstance.getAllPromptConfigsLightList().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GPromptTemplateLightView]**](GPromptTemplateLightView.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getAllowedPromptPlaceholders"></a>
# **getAllowedPromptPlaceholders**
> AllowedPromptPlaceholders getAllowedPromptPlaceholders(promptUse, opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminPromptsControllerApi();
let promptUse = "promptUse_example"; // String | 
let opts = { 
  'agentPrompt': true // Boolean | 
};
apiInstance.getAllowedPromptPlaceholders(promptUse, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **promptUse** | **String**|  | 
 **agentPrompt** | **Boolean**|  | [optional] 

### Return type

[**AllowedPromptPlaceholders**](AllowedPromptPlaceholders.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getKnownPromptPlaceholders"></a>
# **getKnownPromptPlaceholders**
> KnownPromptPlaceholders getKnownPromptPlaceholders()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminPromptsControllerApi();
apiInstance.getKnownPromptPlaceholders().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**KnownPromptPlaceholders**](KnownPromptPlaceholders.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getPromptCategories"></a>
# **getPromptCategories**
> [&#x27;String&#x27;] getPromptCategories()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminPromptsControllerApi();
apiInstance.getPromptCategories().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

**[&#x27;String&#x27;]**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getPromptConfigByFilter"></a>
# **getPromptConfigByFilter**
> GPromptTemplateConfig getPromptConfigByFilter(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminPromptsControllerApi();
let body = new BrainClient.PromptFilter(); // PromptFilter | 

apiInstance.getPromptConfigByFilter(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**PromptFilter**](PromptFilter.md)|  | 

### Return type

[**GPromptTemplateConfig**](GPromptTemplateConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="insertPromptConfig"></a>
# **insertPromptConfig**
> GPromptTemplateConfig insertPromptConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminPromptsControllerApi();
let body = new BrainClient.GPromptTemplateConfig(); // GPromptTemplateConfig | 

apiInstance.insertPromptConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GPromptTemplateConfig**](GPromptTemplateConfig.md)|  | 

### Return type

[**GPromptTemplateConfig**](GPromptTemplateConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="isPromptTemplateEditingEnabled"></a>
# **isPromptTemplateEditingEnabled**
> &#x27;Boolean&#x27; isPromptTemplateEditingEnabled()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminPromptsControllerApi();
apiInstance.isPromptTemplateEditingEnabled().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

**&#x27;Boolean&#x27;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="updatePromptConfig"></a>
# **updatePromptConfig**
> GPromptTemplateConfig updatePromptConfig(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminPromptsControllerApi();
let body = new BrainClient.GPromptTemplateConfig(); // GPromptTemplateConfig | 

apiInstance.updatePromptConfig(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GPromptTemplateConfig**](GPromptTemplateConfig.md)|  | 

### Return type

[**GPromptTemplateConfig**](GPromptTemplateConfig.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

