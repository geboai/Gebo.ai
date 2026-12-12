# GeboAiClient.GlpiSearchServiceControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**restAggregateGlpi**](GlpiSearchServiceControllerApi.md#restAggregateGlpi) | **POST** /api/users/GlpiSearchServiceController/aggregate | 
[**restCreateCustomTemplateParamsMapGlpi**](GlpiSearchServiceControllerApi.md#restCreateCustomTemplateParamsMapGlpi) | **POST** /api/users/GlpiSearchServiceController/createCustomTemplateParamsMap | 
[**restExtractRelatedAnalisysReferencesGlpi**](GlpiSearchServiceControllerApi.md#restExtractRelatedAnalisysReferencesGlpi) | **POST** /api/users/GlpiSearchServiceController/extractRelatedAnalisysReferences | 
[**restFindSystemByIdGlpi**](GlpiSearchServiceControllerApi.md#restFindSystemByIdGlpi) | **GET** /api/users/GlpiSearchServiceController/findSystemById | 
[**restFindSystemBySearchResultGlpi**](GlpiSearchServiceControllerApi.md#restFindSystemBySearchResultGlpi) | **POST** /api/users/GlpiSearchServiceController/findSystemBySearchResult | 
[**restGetCachedCataloguesGlpi**](GlpiSearchServiceControllerApi.md#restGetCachedCataloguesGlpi) | **GET** /api/users/GlpiSearchServiceController/getCachedCatalogues | 
[**restGetCataloguesListSampleGlpi**](GlpiSearchServiceControllerApi.md#restGetCataloguesListSampleGlpi) | **GET** /api/users/GlpiSearchServiceController/getCataloguesListSample | 
[**restGetDescriptionGlpi**](GlpiSearchServiceControllerApi.md#restGetDescriptionGlpi) | **GET** /api/users/GlpiSearchServiceController/getDescription | 
[**restGetIdGlpi**](GlpiSearchServiceControllerApi.md#restGetIdGlpi) | **GET** /api/users/GlpiSearchServiceController/getId | 
[**restGetMessagingModuleIdGlpi**](GlpiSearchServiceControllerApi.md#restGetMessagingModuleIdGlpi) | **GET** /api/users/GlpiSearchServiceController/getMessagingModuleId | 
[**restGetNativePromptTemplateUseCodeGlpi**](GlpiSearchServiceControllerApi.md#restGetNativePromptTemplateUseCodeGlpi) | **GET** /api/users/GlpiSearchServiceController/getNativePromptTemplateUseCode | 
[**restGetProductIdGlpi**](GlpiSearchServiceControllerApi.md#restGetProductIdGlpi) | **GET** /api/users/GlpiSearchServiceController/getProductId | 
[**restGetQueriesGenerationPromptUseCodeGlpi**](GlpiSearchServiceControllerApi.md#restGetQueriesGenerationPromptUseCodeGlpi) | **GET** /api/users/GlpiSearchServiceController/getQueriesGenerationPromptUseCode | 
[**restGetSearchableSystemsGlpi**](GlpiSearchServiceControllerApi.md#restGetSearchableSystemsGlpi) | **GET** /api/users/GlpiSearchServiceController/getSearchableSystems | 
[**restIsEnabledGlpi**](GlpiSearchServiceControllerApi.md#restIsEnabledGlpi) | **GET** /api/users/GlpiSearchServiceController/isEnabled | 
[**restNativeSearchGlpi**](GlpiSearchServiceControllerApi.md#restNativeSearchGlpi) | **POST** /api/users/GlpiSearchServiceController/nativeSearch | 
[**restSearchGlpi**](GlpiSearchServiceControllerApi.md#restSearchGlpi) | **POST** /api/users/GlpiSearchServiceController/search | 

<a name="restAggregateGlpi"></a>
# **restAggregateGlpi**
> GlpiResultsExtractionData restAggregateGlpi(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSearchServiceControllerApi();
let body = new GeboAiClient.AggregateRequestBodyGlpiResultsExtractionData(); // AggregateRequestBodyGlpiResultsExtractionData | 

apiInstance.restAggregateGlpi(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**AggregateRequestBodyGlpiResultsExtractionData**](AggregateRequestBodyGlpiResultsExtractionData.md)|  | 

### Return type

[**GlpiResultsExtractionData**](GlpiResultsExtractionData.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restCreateCustomTemplateParamsMapGlpi"></a>
# **restCreateCustomTemplateParamsMapGlpi**
> {&#x27;String&#x27;: Object} restCreateCustomTemplateParamsMapGlpi(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSearchServiceControllerApi();
let body = new GeboAiClient.CustomTemplateParamsRequestBody(); // CustomTemplateParamsRequestBody | 

apiInstance.restCreateCustomTemplateParamsMapGlpi(body).then((data) => {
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

<a name="restExtractRelatedAnalisysReferencesGlpi"></a>
# **restExtractRelatedAnalisysReferencesGlpi**
> SearchResultAnalisysOutcome restExtractRelatedAnalisysReferencesGlpi(body, systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSearchServiceControllerApi();
let body = new GeboAiClient.GlpiResultsExtractionData(); // GlpiResultsExtractionData | 
let systemId = "systemId_example"; // String | 

apiInstance.restExtractRelatedAnalisysReferencesGlpi(body, systemId).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GlpiResultsExtractionData**](GlpiResultsExtractionData.md)|  | 
 **systemId** | **String**|  | 

### Return type

[**SearchResultAnalisysOutcome**](SearchResultAnalisysOutcome.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restFindSystemByIdGlpi"></a>
# **restFindSystemByIdGlpi**
> SearchableSystemMetaData restFindSystemByIdGlpi(systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSearchServiceControllerApi();
let systemId = "systemId_example"; // String | 

apiInstance.restFindSystemByIdGlpi(systemId).then((data) => {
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

<a name="restFindSystemBySearchResultGlpi"></a>
# **restFindSystemBySearchResultGlpi**
> SearchableSystemMetaData restFindSystemBySearchResultGlpi(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSearchServiceControllerApi();
let body = new GeboAiClient.SearchResult(); // SearchResult | 

apiInstance.restFindSystemBySearchResultGlpi(body).then((data) => {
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

<a name="restGetCachedCataloguesGlpi"></a>
# **restGetCachedCataloguesGlpi**
> [CatalogueSample] restGetCachedCataloguesGlpi(opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSearchServiceControllerApi();
let opts = { 
  'systemConfigurationCode': "systemConfigurationCode_example" // String | 
};
apiInstance.restGetCachedCataloguesGlpi(opts).then((data) => {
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

<a name="restGetCataloguesListSampleGlpi"></a>
# **restGetCataloguesListSampleGlpi**
> [CatalogueSample] restGetCataloguesListSampleGlpi(configurationCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSearchServiceControllerApi();
let configurationCode = "configurationCode_example"; // String | 

apiInstance.restGetCataloguesListSampleGlpi(configurationCode).then((data) => {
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

<a name="restGetDescriptionGlpi"></a>
# **restGetDescriptionGlpi**
> &#x27;String&#x27; restGetDescriptionGlpi()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSearchServiceControllerApi();
apiInstance.restGetDescriptionGlpi().then((data) => {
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

<a name="restGetIdGlpi"></a>
# **restGetIdGlpi**
> &#x27;String&#x27; restGetIdGlpi()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSearchServiceControllerApi();
apiInstance.restGetIdGlpi().then((data) => {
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

<a name="restGetMessagingModuleIdGlpi"></a>
# **restGetMessagingModuleIdGlpi**
> &#x27;String&#x27; restGetMessagingModuleIdGlpi()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSearchServiceControllerApi();
apiInstance.restGetMessagingModuleIdGlpi().then((data) => {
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

<a name="restGetNativePromptTemplateUseCodeGlpi"></a>
# **restGetNativePromptTemplateUseCodeGlpi**
> &#x27;String&#x27; restGetNativePromptTemplateUseCodeGlpi()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSearchServiceControllerApi();
apiInstance.restGetNativePromptTemplateUseCodeGlpi().then((data) => {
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

<a name="restGetProductIdGlpi"></a>
# **restGetProductIdGlpi**
> &#x27;String&#x27; restGetProductIdGlpi()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSearchServiceControllerApi();
apiInstance.restGetProductIdGlpi().then((data) => {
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

<a name="restGetQueriesGenerationPromptUseCodeGlpi"></a>
# **restGetQueriesGenerationPromptUseCodeGlpi**
> &#x27;String&#x27; restGetQueriesGenerationPromptUseCodeGlpi()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSearchServiceControllerApi();
apiInstance.restGetQueriesGenerationPromptUseCodeGlpi().then((data) => {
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

<a name="restGetSearchableSystemsGlpi"></a>
# **restGetSearchableSystemsGlpi**
> [SearchableSystemMetaData] restGetSearchableSystemsGlpi()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSearchServiceControllerApi();
apiInstance.restGetSearchableSystemsGlpi().then((data) => {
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

<a name="restIsEnabledGlpi"></a>
# **restIsEnabledGlpi**
> &#x27;Boolean&#x27; restIsEnabledGlpi()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSearchServiceControllerApi();
apiInstance.restIsEnabledGlpi().then((data) => {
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

<a name="restNativeSearchGlpi"></a>
# **restNativeSearchGlpi**
> [SearchResult] restNativeSearchGlpi(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSearchServiceControllerApi();
let body = new GeboAiClient.GlpiSearchFilter(); // GlpiSearchFilter | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restNativeSearchGlpi(body, systemId, nEntryLimit, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GlpiSearchFilter**](GlpiSearchFilter.md)|  | 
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

<a name="restSearchGlpi"></a>
# **restSearchGlpi**
> [SearchResult] restSearchGlpi(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GlpiSearchServiceControllerApi();
let body = new GeboAiClient.SearchQuery(); // SearchQuery | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restSearchGlpi(body, systemId, nEntryLimit, opts).then((data) => {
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

