# GeboAiClient.ConfluenceSearchServiceControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**restAggregateConfluence**](ConfluenceSearchServiceControllerApi.md#restAggregateConfluence) | **POST** /api/users/ConfluenceSearchServiceController/aggregate | 
[**restCreateCustomTemplateParamsMapConfluence**](ConfluenceSearchServiceControllerApi.md#restCreateCustomTemplateParamsMapConfluence) | **POST** /api/users/ConfluenceSearchServiceController/createCustomTemplateParamsMap | 
[**restExtractRelatedAnalisysReferencesConfluence**](ConfluenceSearchServiceControllerApi.md#restExtractRelatedAnalisysReferencesConfluence) | **POST** /api/users/ConfluenceSearchServiceController/extractRelatedAnalisysReferences | 
[**restFindSystemByIdConfluence**](ConfluenceSearchServiceControllerApi.md#restFindSystemByIdConfluence) | **GET** /api/users/ConfluenceSearchServiceController/findSystemById | 
[**restFindSystemBySearchResultConfluence**](ConfluenceSearchServiceControllerApi.md#restFindSystemBySearchResultConfluence) | **POST** /api/users/ConfluenceSearchServiceController/findSystemBySearchResult | 
[**restGetCachedCataloguesConfluence**](ConfluenceSearchServiceControllerApi.md#restGetCachedCataloguesConfluence) | **GET** /api/users/ConfluenceSearchServiceController/getCachedCatalogues | 
[**restGetCataloguesListSampleConfluence**](ConfluenceSearchServiceControllerApi.md#restGetCataloguesListSampleConfluence) | **GET** /api/users/ConfluenceSearchServiceController/getCataloguesListSample | 
[**restGetDescriptionConfluence**](ConfluenceSearchServiceControllerApi.md#restGetDescriptionConfluence) | **GET** /api/users/ConfluenceSearchServiceController/getDescription | 
[**restGetIdConfluence**](ConfluenceSearchServiceControllerApi.md#restGetIdConfluence) | **GET** /api/users/ConfluenceSearchServiceController/getId | 
[**restGetMessagingModuleIdConfluence**](ConfluenceSearchServiceControllerApi.md#restGetMessagingModuleIdConfluence) | **GET** /api/users/ConfluenceSearchServiceController/getMessagingModuleId | 
[**restGetNativePromptTemplateUseCodeConfluence**](ConfluenceSearchServiceControllerApi.md#restGetNativePromptTemplateUseCodeConfluence) | **GET** /api/users/ConfluenceSearchServiceController/getNativePromptTemplateUseCode | 
[**restGetProductIdConfluence**](ConfluenceSearchServiceControllerApi.md#restGetProductIdConfluence) | **GET** /api/users/ConfluenceSearchServiceController/getProductId | 
[**restGetQueriesGenerationPromptUseCodeConfluence**](ConfluenceSearchServiceControllerApi.md#restGetQueriesGenerationPromptUseCodeConfluence) | **GET** /api/users/ConfluenceSearchServiceController/getQueriesGenerationPromptUseCode | 
[**restGetSearchableSystemsConfluence**](ConfluenceSearchServiceControllerApi.md#restGetSearchableSystemsConfluence) | **GET** /api/users/ConfluenceSearchServiceController/getSearchableSystems | 
[**restIsEnabledConfluence**](ConfluenceSearchServiceControllerApi.md#restIsEnabledConfluence) | **GET** /api/users/ConfluenceSearchServiceController/isEnabled | 
[**restNativeSearchConfluence**](ConfluenceSearchServiceControllerApi.md#restNativeSearchConfluence) | **POST** /api/users/ConfluenceSearchServiceController/nativeSearch | 
[**restSearchConfluence**](ConfluenceSearchServiceControllerApi.md#restSearchConfluence) | **POST** /api/users/ConfluenceSearchServiceController/search | 

<a name="restAggregateConfluence"></a>
# **restAggregateConfluence**
> ConfluenceResultsExtractionData restAggregateConfluence(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ConfluenceSearchServiceControllerApi();
let body = new GeboAiClient.AggregateRequestBodyConfluenceResultsExtractionData(); // AggregateRequestBodyConfluenceResultsExtractionData | 

apiInstance.restAggregateConfluence(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**AggregateRequestBodyConfluenceResultsExtractionData**](AggregateRequestBodyConfluenceResultsExtractionData.md)|  | 

### Return type

[**ConfluenceResultsExtractionData**](ConfluenceResultsExtractionData.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restCreateCustomTemplateParamsMapConfluence"></a>
# **restCreateCustomTemplateParamsMapConfluence**
> {&#x27;String&#x27;: Object} restCreateCustomTemplateParamsMapConfluence(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ConfluenceSearchServiceControllerApi();
let body = new GeboAiClient.CustomTemplateParamsRequestBody(); // CustomTemplateParamsRequestBody | 

apiInstance.restCreateCustomTemplateParamsMapConfluence(body).then((data) => {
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

<a name="restExtractRelatedAnalisysReferencesConfluence"></a>
# **restExtractRelatedAnalisysReferencesConfluence**
> SearchResultAnalisysOutcome restExtractRelatedAnalisysReferencesConfluence(body, systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ConfluenceSearchServiceControllerApi();
let body = new GeboAiClient.ConfluenceResultsExtractionData(); // ConfluenceResultsExtractionData | 
let systemId = "systemId_example"; // String | 

apiInstance.restExtractRelatedAnalisysReferencesConfluence(body, systemId).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ConfluenceResultsExtractionData**](ConfluenceResultsExtractionData.md)|  | 
 **systemId** | **String**|  | 

### Return type

[**SearchResultAnalisysOutcome**](SearchResultAnalisysOutcome.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restFindSystemByIdConfluence"></a>
# **restFindSystemByIdConfluence**
> SearchableSystemMetaData restFindSystemByIdConfluence(systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ConfluenceSearchServiceControllerApi();
let systemId = "systemId_example"; // String | 

apiInstance.restFindSystemByIdConfluence(systemId).then((data) => {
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

<a name="restFindSystemBySearchResultConfluence"></a>
# **restFindSystemBySearchResultConfluence**
> SearchableSystemMetaData restFindSystemBySearchResultConfluence(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ConfluenceSearchServiceControllerApi();
let body = new GeboAiClient.SearchResult(); // SearchResult | 

apiInstance.restFindSystemBySearchResultConfluence(body).then((data) => {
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

<a name="restGetCachedCataloguesConfluence"></a>
# **restGetCachedCataloguesConfluence**
> [CatalogueSample] restGetCachedCataloguesConfluence(opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ConfluenceSearchServiceControllerApi();
let opts = { 
  'systemConfigurationCode': "systemConfigurationCode_example" // String | 
};
apiInstance.restGetCachedCataloguesConfluence(opts).then((data) => {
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

<a name="restGetCataloguesListSampleConfluence"></a>
# **restGetCataloguesListSampleConfluence**
> [CatalogueSample] restGetCataloguesListSampleConfluence(configurationCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ConfluenceSearchServiceControllerApi();
let configurationCode = "configurationCode_example"; // String | 

apiInstance.restGetCataloguesListSampleConfluence(configurationCode).then((data) => {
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

<a name="restGetDescriptionConfluence"></a>
# **restGetDescriptionConfluence**
> &#x27;String&#x27; restGetDescriptionConfluence()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ConfluenceSearchServiceControllerApi();
apiInstance.restGetDescriptionConfluence().then((data) => {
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

<a name="restGetIdConfluence"></a>
# **restGetIdConfluence**
> &#x27;String&#x27; restGetIdConfluence()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ConfluenceSearchServiceControllerApi();
apiInstance.restGetIdConfluence().then((data) => {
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

<a name="restGetMessagingModuleIdConfluence"></a>
# **restGetMessagingModuleIdConfluence**
> &#x27;String&#x27; restGetMessagingModuleIdConfluence()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ConfluenceSearchServiceControllerApi();
apiInstance.restGetMessagingModuleIdConfluence().then((data) => {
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

<a name="restGetNativePromptTemplateUseCodeConfluence"></a>
# **restGetNativePromptTemplateUseCodeConfluence**
> &#x27;String&#x27; restGetNativePromptTemplateUseCodeConfluence()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ConfluenceSearchServiceControllerApi();
apiInstance.restGetNativePromptTemplateUseCodeConfluence().then((data) => {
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

<a name="restGetProductIdConfluence"></a>
# **restGetProductIdConfluence**
> &#x27;String&#x27; restGetProductIdConfluence()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ConfluenceSearchServiceControllerApi();
apiInstance.restGetProductIdConfluence().then((data) => {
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

<a name="restGetQueriesGenerationPromptUseCodeConfluence"></a>
# **restGetQueriesGenerationPromptUseCodeConfluence**
> &#x27;String&#x27; restGetQueriesGenerationPromptUseCodeConfluence()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ConfluenceSearchServiceControllerApi();
apiInstance.restGetQueriesGenerationPromptUseCodeConfluence().then((data) => {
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

<a name="restGetSearchableSystemsConfluence"></a>
# **restGetSearchableSystemsConfluence**
> [SearchableSystemMetaData] restGetSearchableSystemsConfluence()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ConfluenceSearchServiceControllerApi();
apiInstance.restGetSearchableSystemsConfluence().then((data) => {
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

<a name="restIsEnabledConfluence"></a>
# **restIsEnabledConfluence**
> &#x27;Boolean&#x27; restIsEnabledConfluence()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ConfluenceSearchServiceControllerApi();
apiInstance.restIsEnabledConfluence().then((data) => {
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

<a name="restNativeSearchConfluence"></a>
# **restNativeSearchConfluence**
> [SearchResult] restNativeSearchConfluence(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ConfluenceSearchServiceControllerApi();
let body = new GeboAiClient.ConfluenceContentSearchFilter(); // ConfluenceContentSearchFilter | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restNativeSearchConfluence(body, systemId, nEntryLimit, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ConfluenceContentSearchFilter**](ConfluenceContentSearchFilter.md)|  | 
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

<a name="restSearchConfluence"></a>
# **restSearchConfluence**
> [SearchResult] restSearchConfluence(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ConfluenceSearchServiceControllerApi();
let body = new GeboAiClient.SearchQuery(); // SearchQuery | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restSearchConfluence(body, systemId, nEntryLimit, opts).then((data) => {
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

