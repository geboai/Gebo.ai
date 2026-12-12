# GeboAiClient.OpenProjectSearchServiceControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**restAggregateOpenProject**](OpenProjectSearchServiceControllerApi.md#restAggregateOpenProject) | **POST** /api/users/OpenProjectSearchServiceController/aggregate | 
[**restCreateCustomTemplateParamsMapOpenProject**](OpenProjectSearchServiceControllerApi.md#restCreateCustomTemplateParamsMapOpenProject) | **POST** /api/users/OpenProjectSearchServiceController/createCustomTemplateParamsMap | 
[**restExtractRelatedAnalisysReferencesOpenProject**](OpenProjectSearchServiceControllerApi.md#restExtractRelatedAnalisysReferencesOpenProject) | **POST** /api/users/OpenProjectSearchServiceController/extractRelatedAnalisysReferences | 
[**restFindSystemByIdOpenProject**](OpenProjectSearchServiceControllerApi.md#restFindSystemByIdOpenProject) | **GET** /api/users/OpenProjectSearchServiceController/findSystemById | 
[**restFindSystemBySearchResultOpenProject**](OpenProjectSearchServiceControllerApi.md#restFindSystemBySearchResultOpenProject) | **POST** /api/users/OpenProjectSearchServiceController/findSystemBySearchResult | 
[**restGetCachedCataloguesOpenProject**](OpenProjectSearchServiceControllerApi.md#restGetCachedCataloguesOpenProject) | **GET** /api/users/OpenProjectSearchServiceController/getCachedCatalogues | 
[**restGetCataloguesListSampleOpenProject**](OpenProjectSearchServiceControllerApi.md#restGetCataloguesListSampleOpenProject) | **GET** /api/users/OpenProjectSearchServiceController/getCataloguesListSample | 
[**restGetDescriptionOpenProject**](OpenProjectSearchServiceControllerApi.md#restGetDescriptionOpenProject) | **GET** /api/users/OpenProjectSearchServiceController/getDescription | 
[**restGetIdOpenProject**](OpenProjectSearchServiceControllerApi.md#restGetIdOpenProject) | **GET** /api/users/OpenProjectSearchServiceController/getId | 
[**restGetMessagingModuleIdOpenProject**](OpenProjectSearchServiceControllerApi.md#restGetMessagingModuleIdOpenProject) | **GET** /api/users/OpenProjectSearchServiceController/getMessagingModuleId | 
[**restGetNativePromptTemplateUseCodeOpenProject**](OpenProjectSearchServiceControllerApi.md#restGetNativePromptTemplateUseCodeOpenProject) | **GET** /api/users/OpenProjectSearchServiceController/getNativePromptTemplateUseCode | 
[**restGetProductIdOpenProject**](OpenProjectSearchServiceControllerApi.md#restGetProductIdOpenProject) | **GET** /api/users/OpenProjectSearchServiceController/getProductId | 
[**restGetQueriesGenerationPromptUseCodeOpenProject**](OpenProjectSearchServiceControllerApi.md#restGetQueriesGenerationPromptUseCodeOpenProject) | **GET** /api/users/OpenProjectSearchServiceController/getQueriesGenerationPromptUseCode | 
[**restGetSearchableSystemsOpenProject**](OpenProjectSearchServiceControllerApi.md#restGetSearchableSystemsOpenProject) | **GET** /api/users/OpenProjectSearchServiceController/getSearchableSystems | 
[**restIsEnabledOpenProject**](OpenProjectSearchServiceControllerApi.md#restIsEnabledOpenProject) | **GET** /api/users/OpenProjectSearchServiceController/isEnabled | 
[**restNativeSearchOpenProject**](OpenProjectSearchServiceControllerApi.md#restNativeSearchOpenProject) | **POST** /api/users/OpenProjectSearchServiceController/nativeSearch | 
[**restSearchOpenProject**](OpenProjectSearchServiceControllerApi.md#restSearchOpenProject) | **POST** /api/users/OpenProjectSearchServiceController/search | 

<a name="restAggregateOpenProject"></a>
# **restAggregateOpenProject**
> OpenProjectResultsExtractionData restAggregateOpenProject(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSearchServiceControllerApi();
let body = new GeboAiClient.AggregateRequestBodyOpenProjectResultsExtractionData(); // AggregateRequestBodyOpenProjectResultsExtractionData | 

apiInstance.restAggregateOpenProject(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**AggregateRequestBodyOpenProjectResultsExtractionData**](AggregateRequestBodyOpenProjectResultsExtractionData.md)|  | 

### Return type

[**OpenProjectResultsExtractionData**](OpenProjectResultsExtractionData.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restCreateCustomTemplateParamsMapOpenProject"></a>
# **restCreateCustomTemplateParamsMapOpenProject**
> {&#x27;String&#x27;: Object} restCreateCustomTemplateParamsMapOpenProject(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSearchServiceControllerApi();
let body = new GeboAiClient.CustomTemplateParamsRequestBody(); // CustomTemplateParamsRequestBody | 

apiInstance.restCreateCustomTemplateParamsMapOpenProject(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**CustomTemplateParamsRequestBody**](CustomTemplateParamsRequestBody.md)|  | 

### Return type

**{&#x27;String&#x27;: Object}**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restExtractRelatedAnalisysReferencesOpenProject"></a>
# **restExtractRelatedAnalisysReferencesOpenProject**
> SearchResultAnalisysOutcome restExtractRelatedAnalisysReferencesOpenProject(body, systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSearchServiceControllerApi();
let body = new GeboAiClient.OpenProjectResultsExtractionData(); // OpenProjectResultsExtractionData | 
let systemId = "systemId_example"; // String | 

apiInstance.restExtractRelatedAnalisysReferencesOpenProject(body, systemId).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**OpenProjectResultsExtractionData**](OpenProjectResultsExtractionData.md)|  | 
 **systemId** | **String**|  | 

### Return type

[**SearchResultAnalisysOutcome**](SearchResultAnalisysOutcome.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restFindSystemByIdOpenProject"></a>
# **restFindSystemByIdOpenProject**
> SearchableSystemMetaData restFindSystemByIdOpenProject(systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSearchServiceControllerApi();
let systemId = "systemId_example"; // String | 

apiInstance.restFindSystemByIdOpenProject(systemId).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **systemId** | **String**|  | 

### Return type

[**SearchableSystemMetaData**](SearchableSystemMetaData.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="restFindSystemBySearchResultOpenProject"></a>
# **restFindSystemBySearchResultOpenProject**
> SearchableSystemMetaData restFindSystemBySearchResultOpenProject(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSearchServiceControllerApi();
let body = new GeboAiClient.SearchResult(); // SearchResult | 

apiInstance.restFindSystemBySearchResultOpenProject(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**SearchResult**](SearchResult.md)|  | 

### Return type

[**SearchableSystemMetaData**](SearchableSystemMetaData.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restGetCachedCataloguesOpenProject"></a>
# **restGetCachedCataloguesOpenProject**
> [CatalogueSample] restGetCachedCataloguesOpenProject(opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSearchServiceControllerApi();
let opts = { 
  'systemConfigurationCode': "systemConfigurationCode_example" // String | 
};
apiInstance.restGetCachedCataloguesOpenProject(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **systemConfigurationCode** | **String**|  | [optional] 

### Return type

[**[CatalogueSample]**](CatalogueSample.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="restGetCataloguesListSampleOpenProject"></a>
# **restGetCataloguesListSampleOpenProject**
> [CatalogueSample] restGetCataloguesListSampleOpenProject(configurationCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSearchServiceControllerApi();
let configurationCode = "configurationCode_example"; // String | 

apiInstance.restGetCataloguesListSampleOpenProject(configurationCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **configurationCode** | **String**|  | 

### Return type

[**[CatalogueSample]**](CatalogueSample.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="restGetDescriptionOpenProject"></a>
# **restGetDescriptionOpenProject**
> &#x27;String&#x27; restGetDescriptionOpenProject()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSearchServiceControllerApi();
apiInstance.restGetDescriptionOpenProject().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

**&#x27;String&#x27;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: */*

<a name="restGetIdOpenProject"></a>
# **restGetIdOpenProject**
> &#x27;String&#x27; restGetIdOpenProject()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSearchServiceControllerApi();
apiInstance.restGetIdOpenProject().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

**&#x27;String&#x27;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: */*

<a name="restGetMessagingModuleIdOpenProject"></a>
# **restGetMessagingModuleIdOpenProject**
> &#x27;String&#x27; restGetMessagingModuleIdOpenProject()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSearchServiceControllerApi();
apiInstance.restGetMessagingModuleIdOpenProject().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

**&#x27;String&#x27;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: */*

<a name="restGetNativePromptTemplateUseCodeOpenProject"></a>
# **restGetNativePromptTemplateUseCodeOpenProject**
> &#x27;String&#x27; restGetNativePromptTemplateUseCodeOpenProject()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSearchServiceControllerApi();
apiInstance.restGetNativePromptTemplateUseCodeOpenProject().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

**&#x27;String&#x27;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: */*

<a name="restGetProductIdOpenProject"></a>
# **restGetProductIdOpenProject**
> &#x27;String&#x27; restGetProductIdOpenProject()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSearchServiceControllerApi();
apiInstance.restGetProductIdOpenProject().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

**&#x27;String&#x27;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: */*

<a name="restGetQueriesGenerationPromptUseCodeOpenProject"></a>
# **restGetQueriesGenerationPromptUseCodeOpenProject**
> &#x27;String&#x27; restGetQueriesGenerationPromptUseCodeOpenProject()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSearchServiceControllerApi();
apiInstance.restGetQueriesGenerationPromptUseCodeOpenProject().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

**&#x27;String&#x27;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: */*

<a name="restGetSearchableSystemsOpenProject"></a>
# **restGetSearchableSystemsOpenProject**
> [SearchableSystemMetaData] restGetSearchableSystemsOpenProject()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSearchServiceControllerApi();
apiInstance.restGetSearchableSystemsOpenProject().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[SearchableSystemMetaData]**](SearchableSystemMetaData.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="restIsEnabledOpenProject"></a>
# **restIsEnabledOpenProject**
> &#x27;Boolean&#x27; restIsEnabledOpenProject()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSearchServiceControllerApi();
apiInstance.restIsEnabledOpenProject().then((data) => {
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
 - **Accept**: */*

<a name="restNativeSearchOpenProject"></a>
# **restNativeSearchOpenProject**
> [SearchResult] restNativeSearchOpenProject(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSearchServiceControllerApi();
let body = new GeboAiClient.OpenProjectWorkPackagesSearchFilter(); // OpenProjectWorkPackagesSearchFilter | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restNativeSearchOpenProject(body, systemId, nEntryLimit, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**OpenProjectWorkPackagesSearchFilter**](OpenProjectWorkPackagesSearchFilter.md)|  | 
 **systemId** | **String**|  | 
 **nEntryLimit** | **Number**|  | 
 **connectTimeoutMillis** | **Number**|  | [optional] 
 **readTimeoutMillis** | **Number**|  | [optional] 
 **retries** | **Number**|  | [optional] 

### Return type

[**[SearchResult]**](SearchResult.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restSearchOpenProject"></a>
# **restSearchOpenProject**
> [SearchResult] restSearchOpenProject(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.OpenProjectSearchServiceControllerApi();
let body = new GeboAiClient.SearchQuery(); // SearchQuery | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restSearchOpenProject(body, systemId, nEntryLimit, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**SearchQuery**](SearchQuery.md)|  | 
 **systemId** | **String**|  | 
 **nEntryLimit** | **Number**|  | 
 **connectTimeoutMillis** | **Number**|  | [optional] 
 **readTimeoutMillis** | **Number**|  | [optional] 
 **retries** | **Number**|  | [optional] 

### Return type

[**[SearchResult]**](SearchResult.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

