# GeboAiClient.SharePointSearchServiceControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**restAggregateSharePoint**](SharePointSearchServiceControllerApi.md#restAggregateSharePoint) | **POST** /api/users/SharePointSearchServiceController/aggregate | 
[**restCreateCustomTemplateParamsMapSharePoint**](SharePointSearchServiceControllerApi.md#restCreateCustomTemplateParamsMapSharePoint) | **POST** /api/users/SharePointSearchServiceController/createCustomTemplateParamsMap | 
[**restExtractRelatedAnalisysReferencesSharePoint**](SharePointSearchServiceControllerApi.md#restExtractRelatedAnalisysReferencesSharePoint) | **POST** /api/users/SharePointSearchServiceController/extractRelatedAnalisysReferences | 
[**restFindSystemByIdSharePoint**](SharePointSearchServiceControllerApi.md#restFindSystemByIdSharePoint) | **GET** /api/users/SharePointSearchServiceController/findSystemById | 
[**restFindSystemBySearchResultSharePoint**](SharePointSearchServiceControllerApi.md#restFindSystemBySearchResultSharePoint) | **POST** /api/users/SharePointSearchServiceController/findSystemBySearchResult | 
[**restGetCachedCataloguesSharePoint**](SharePointSearchServiceControllerApi.md#restGetCachedCataloguesSharePoint) | **GET** /api/users/SharePointSearchServiceController/getCachedCatalogues | 
[**restGetCataloguesListSampleSharePoint**](SharePointSearchServiceControllerApi.md#restGetCataloguesListSampleSharePoint) | **GET** /api/users/SharePointSearchServiceController/getCataloguesListSample | 
[**restGetDescriptionSharePoint**](SharePointSearchServiceControllerApi.md#restGetDescriptionSharePoint) | **GET** /api/users/SharePointSearchServiceController/getDescription | 
[**restGetIdSharePoint**](SharePointSearchServiceControllerApi.md#restGetIdSharePoint) | **GET** /api/users/SharePointSearchServiceController/getId | 
[**restGetMessagingModuleIdSharePoint**](SharePointSearchServiceControllerApi.md#restGetMessagingModuleIdSharePoint) | **GET** /api/users/SharePointSearchServiceController/getMessagingModuleId | 
[**restGetNativePromptTemplateUseCodeSharePoint**](SharePointSearchServiceControllerApi.md#restGetNativePromptTemplateUseCodeSharePoint) | **GET** /api/users/SharePointSearchServiceController/getNativePromptTemplateUseCode | 
[**restGetProductIdSharePoint**](SharePointSearchServiceControllerApi.md#restGetProductIdSharePoint) | **GET** /api/users/SharePointSearchServiceController/getProductId | 
[**restGetQueriesGenerationPromptUseCodeSharePoint**](SharePointSearchServiceControllerApi.md#restGetQueriesGenerationPromptUseCodeSharePoint) | **GET** /api/users/SharePointSearchServiceController/getQueriesGenerationPromptUseCode | 
[**restGetSearchableSystemsSharePoint**](SharePointSearchServiceControllerApi.md#restGetSearchableSystemsSharePoint) | **GET** /api/users/SharePointSearchServiceController/getSearchableSystems | 
[**restIsEnabledSharePoint**](SharePointSearchServiceControllerApi.md#restIsEnabledSharePoint) | **GET** /api/users/SharePointSearchServiceController/isEnabled | 
[**restNativeSearchSharePoint**](SharePointSearchServiceControllerApi.md#restNativeSearchSharePoint) | **POST** /api/users/SharePointSearchServiceController/nativeSearch | 
[**restSearchSharePoint**](SharePointSearchServiceControllerApi.md#restSearchSharePoint) | **POST** /api/users/SharePointSearchServiceController/search | 

<a name="restAggregateSharePoint"></a>
# **restAggregateSharePoint**
> MicrosoftResultsExtractionData restAggregateSharePoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SharePointSearchServiceControllerApi();
let body = new GeboAiClient.AggregateRequestBodyMicrosoftResultsExtractionData(); // AggregateRequestBodyMicrosoftResultsExtractionData | 

apiInstance.restAggregateSharePoint(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**AggregateRequestBodyMicrosoftResultsExtractionData**](AggregateRequestBodyMicrosoftResultsExtractionData.md)|  | 

### Return type

[**MicrosoftResultsExtractionData**](MicrosoftResultsExtractionData.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restCreateCustomTemplateParamsMapSharePoint"></a>
# **restCreateCustomTemplateParamsMapSharePoint**
> {&#x27;String&#x27;: Object} restCreateCustomTemplateParamsMapSharePoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SharePointSearchServiceControllerApi();
let body = new GeboAiClient.CustomTemplateParamsRequestBody(); // CustomTemplateParamsRequestBody | 

apiInstance.restCreateCustomTemplateParamsMapSharePoint(body).then((data) => {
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

<a name="restExtractRelatedAnalisysReferencesSharePoint"></a>
# **restExtractRelatedAnalisysReferencesSharePoint**
> SearchResultAnalisysOutcome restExtractRelatedAnalisysReferencesSharePoint(body, systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SharePointSearchServiceControllerApi();
let body = new GeboAiClient.MicrosoftResultsExtractionData(); // MicrosoftResultsExtractionData | 
let systemId = "systemId_example"; // String | 

apiInstance.restExtractRelatedAnalisysReferencesSharePoint(body, systemId).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**MicrosoftResultsExtractionData**](MicrosoftResultsExtractionData.md)|  | 
 **systemId** | **String**|  | 

### Return type

[**SearchResultAnalisysOutcome**](SearchResultAnalisysOutcome.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restFindSystemByIdSharePoint"></a>
# **restFindSystemByIdSharePoint**
> SearchableSystemMetaData restFindSystemByIdSharePoint(systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SharePointSearchServiceControllerApi();
let systemId = "systemId_example"; // String | 

apiInstance.restFindSystemByIdSharePoint(systemId).then((data) => {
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

<a name="restFindSystemBySearchResultSharePoint"></a>
# **restFindSystemBySearchResultSharePoint**
> SearchableSystemMetaData restFindSystemBySearchResultSharePoint(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SharePointSearchServiceControllerApi();
let body = new GeboAiClient.SearchResult(); // SearchResult | 

apiInstance.restFindSystemBySearchResultSharePoint(body).then((data) => {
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

<a name="restGetCachedCataloguesSharePoint"></a>
# **restGetCachedCataloguesSharePoint**
> [CatalogueSample] restGetCachedCataloguesSharePoint(opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SharePointSearchServiceControllerApi();
let opts = { 
  'systemConfigurationCode': "systemConfigurationCode_example" // String | 
};
apiInstance.restGetCachedCataloguesSharePoint(opts).then((data) => {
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

<a name="restGetCataloguesListSampleSharePoint"></a>
# **restGetCataloguesListSampleSharePoint**
> [CatalogueSample] restGetCataloguesListSampleSharePoint(configurationCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SharePointSearchServiceControllerApi();
let configurationCode = "configurationCode_example"; // String | 

apiInstance.restGetCataloguesListSampleSharePoint(configurationCode).then((data) => {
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

<a name="restGetDescriptionSharePoint"></a>
# **restGetDescriptionSharePoint**
> &#x27;String&#x27; restGetDescriptionSharePoint()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SharePointSearchServiceControllerApi();
apiInstance.restGetDescriptionSharePoint().then((data) => {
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

<a name="restGetIdSharePoint"></a>
# **restGetIdSharePoint**
> &#x27;String&#x27; restGetIdSharePoint()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SharePointSearchServiceControllerApi();
apiInstance.restGetIdSharePoint().then((data) => {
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

<a name="restGetMessagingModuleIdSharePoint"></a>
# **restGetMessagingModuleIdSharePoint**
> &#x27;String&#x27; restGetMessagingModuleIdSharePoint()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SharePointSearchServiceControllerApi();
apiInstance.restGetMessagingModuleIdSharePoint().then((data) => {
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

<a name="restGetNativePromptTemplateUseCodeSharePoint"></a>
# **restGetNativePromptTemplateUseCodeSharePoint**
> &#x27;String&#x27; restGetNativePromptTemplateUseCodeSharePoint()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SharePointSearchServiceControllerApi();
apiInstance.restGetNativePromptTemplateUseCodeSharePoint().then((data) => {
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

<a name="restGetProductIdSharePoint"></a>
# **restGetProductIdSharePoint**
> &#x27;String&#x27; restGetProductIdSharePoint()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SharePointSearchServiceControllerApi();
apiInstance.restGetProductIdSharePoint().then((data) => {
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

<a name="restGetQueriesGenerationPromptUseCodeSharePoint"></a>
# **restGetQueriesGenerationPromptUseCodeSharePoint**
> &#x27;String&#x27; restGetQueriesGenerationPromptUseCodeSharePoint()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SharePointSearchServiceControllerApi();
apiInstance.restGetQueriesGenerationPromptUseCodeSharePoint().then((data) => {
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

<a name="restGetSearchableSystemsSharePoint"></a>
# **restGetSearchableSystemsSharePoint**
> [SearchableSystemMetaData] restGetSearchableSystemsSharePoint()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SharePointSearchServiceControllerApi();
apiInstance.restGetSearchableSystemsSharePoint().then((data) => {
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

<a name="restIsEnabledSharePoint"></a>
# **restIsEnabledSharePoint**
> &#x27;Boolean&#x27; restIsEnabledSharePoint()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SharePointSearchServiceControllerApi();
apiInstance.restIsEnabledSharePoint().then((data) => {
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

<a name="restNativeSearchSharePoint"></a>
# **restNativeSearchSharePoint**
> [SearchResult] restNativeSearchSharePoint(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SharePointSearchServiceControllerApi();
let body = new GeboAiClient.SharePointSearchFilter(); // SharePointSearchFilter | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restNativeSearchSharePoint(body, systemId, nEntryLimit, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**SharePointSearchFilter**](SharePointSearchFilter.md)|  | 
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

<a name="restSearchSharePoint"></a>
# **restSearchSharePoint**
> [SearchResult] restSearchSharePoint(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.SharePointSearchServiceControllerApi();
let body = new GeboAiClient.SearchQuery(); // SearchQuery | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restSearchSharePoint(body, systemId, nEntryLimit, opts).then((data) => {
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

