# GeboAiClient.ZammadSearchServiceControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**restAggregateZammad**](ZammadSearchServiceControllerApi.md#restAggregateZammad) | **POST** /api/users/ZammadSearchServiceController/aggregate | 
[**restCreateCustomTemplateParamsMapZammad**](ZammadSearchServiceControllerApi.md#restCreateCustomTemplateParamsMapZammad) | **POST** /api/users/ZammadSearchServiceController/createCustomTemplateParamsMap | 
[**restExtractRelatedAnalisysReferencesZammad**](ZammadSearchServiceControllerApi.md#restExtractRelatedAnalisysReferencesZammad) | **POST** /api/users/ZammadSearchServiceController/extractRelatedAnalisysReferences | 
[**restFindSystemByIdZammad**](ZammadSearchServiceControllerApi.md#restFindSystemByIdZammad) | **GET** /api/users/ZammadSearchServiceController/findSystemById | 
[**restFindSystemBySearchResultZammad**](ZammadSearchServiceControllerApi.md#restFindSystemBySearchResultZammad) | **POST** /api/users/ZammadSearchServiceController/findSystemBySearchResult | 
[**restGetCachedCataloguesZammad**](ZammadSearchServiceControllerApi.md#restGetCachedCataloguesZammad) | **GET** /api/users/ZammadSearchServiceController/getCachedCatalogues | 
[**restGetCataloguesListSampleZammad**](ZammadSearchServiceControllerApi.md#restGetCataloguesListSampleZammad) | **GET** /api/users/ZammadSearchServiceController/getCataloguesListSample | 
[**restGetDescriptionZammad**](ZammadSearchServiceControllerApi.md#restGetDescriptionZammad) | **GET** /api/users/ZammadSearchServiceController/getDescription | 
[**restGetIdZammad**](ZammadSearchServiceControllerApi.md#restGetIdZammad) | **GET** /api/users/ZammadSearchServiceController/getId | 
[**restGetMessagingModuleIdZammad**](ZammadSearchServiceControllerApi.md#restGetMessagingModuleIdZammad) | **GET** /api/users/ZammadSearchServiceController/getMessagingModuleId | 
[**restGetNativePromptTemplateUseCodeZammad**](ZammadSearchServiceControllerApi.md#restGetNativePromptTemplateUseCodeZammad) | **GET** /api/users/ZammadSearchServiceController/getNativePromptTemplateUseCode | 
[**restGetProductIdZammad**](ZammadSearchServiceControllerApi.md#restGetProductIdZammad) | **GET** /api/users/ZammadSearchServiceController/getProductId | 
[**restGetQueriesGenerationPromptUseCodeZammad**](ZammadSearchServiceControllerApi.md#restGetQueriesGenerationPromptUseCodeZammad) | **GET** /api/users/ZammadSearchServiceController/getQueriesGenerationPromptUseCode | 
[**restGetSearchableSystemsZammad**](ZammadSearchServiceControllerApi.md#restGetSearchableSystemsZammad) | **GET** /api/users/ZammadSearchServiceController/getSearchableSystems | 
[**restIsEnabledZammad**](ZammadSearchServiceControllerApi.md#restIsEnabledZammad) | **GET** /api/users/ZammadSearchServiceController/isEnabled | 
[**restNativeSearchZammad**](ZammadSearchServiceControllerApi.md#restNativeSearchZammad) | **POST** /api/users/ZammadSearchServiceController/nativeSearch | 
[**restSearchZammad**](ZammadSearchServiceControllerApi.md#restSearchZammad) | **POST** /api/users/ZammadSearchServiceController/search | 

<a name="restAggregateZammad"></a>
# **restAggregateZammad**
> ZammadResultsExtractionData restAggregateZammad(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSearchServiceControllerApi();
let body = new GeboAiClient.AggregateRequestBodyZammadResultsExtractionData(); // AggregateRequestBodyZammadResultsExtractionData | 

apiInstance.restAggregateZammad(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**AggregateRequestBodyZammadResultsExtractionData**](AggregateRequestBodyZammadResultsExtractionData.md)|  | 

### Return type

[**ZammadResultsExtractionData**](ZammadResultsExtractionData.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restCreateCustomTemplateParamsMapZammad"></a>
# **restCreateCustomTemplateParamsMapZammad**
> {&#x27;String&#x27;: Object} restCreateCustomTemplateParamsMapZammad(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSearchServiceControllerApi();
let body = new GeboAiClient.CustomTemplateParamsRequestBody(); // CustomTemplateParamsRequestBody | 

apiInstance.restCreateCustomTemplateParamsMapZammad(body).then((data) => {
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

<a name="restExtractRelatedAnalisysReferencesZammad"></a>
# **restExtractRelatedAnalisysReferencesZammad**
> SearchResultAnalisysOutcome restExtractRelatedAnalisysReferencesZammad(body, systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSearchServiceControllerApi();
let body = new GeboAiClient.ZammadResultsExtractionData(); // ZammadResultsExtractionData | 
let systemId = "systemId_example"; // String | 

apiInstance.restExtractRelatedAnalisysReferencesZammad(body, systemId).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ZammadResultsExtractionData**](ZammadResultsExtractionData.md)|  | 
 **systemId** | **String**|  | 

### Return type

[**SearchResultAnalisysOutcome**](SearchResultAnalisysOutcome.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restFindSystemByIdZammad"></a>
# **restFindSystemByIdZammad**
> SearchableSystemMetaData restFindSystemByIdZammad(systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSearchServiceControllerApi();
let systemId = "systemId_example"; // String | 

apiInstance.restFindSystemByIdZammad(systemId).then((data) => {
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

<a name="restFindSystemBySearchResultZammad"></a>
# **restFindSystemBySearchResultZammad**
> SearchableSystemMetaData restFindSystemBySearchResultZammad(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSearchServiceControllerApi();
let body = new GeboAiClient.SearchResult(); // SearchResult | 

apiInstance.restFindSystemBySearchResultZammad(body).then((data) => {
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

<a name="restGetCachedCataloguesZammad"></a>
# **restGetCachedCataloguesZammad**
> [CatalogueSample] restGetCachedCataloguesZammad(opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSearchServiceControllerApi();
let opts = { 
  'systemConfigurationCode': "systemConfigurationCode_example" // String | 
};
apiInstance.restGetCachedCataloguesZammad(opts).then((data) => {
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

<a name="restGetCataloguesListSampleZammad"></a>
# **restGetCataloguesListSampleZammad**
> [CatalogueSample] restGetCataloguesListSampleZammad(configurationCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSearchServiceControllerApi();
let configurationCode = "configurationCode_example"; // String | 

apiInstance.restGetCataloguesListSampleZammad(configurationCode).then((data) => {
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

<a name="restGetDescriptionZammad"></a>
# **restGetDescriptionZammad**
> &#x27;String&#x27; restGetDescriptionZammad()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSearchServiceControllerApi();
apiInstance.restGetDescriptionZammad().then((data) => {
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

<a name="restGetIdZammad"></a>
# **restGetIdZammad**
> &#x27;String&#x27; restGetIdZammad()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSearchServiceControllerApi();
apiInstance.restGetIdZammad().then((data) => {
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

<a name="restGetMessagingModuleIdZammad"></a>
# **restGetMessagingModuleIdZammad**
> &#x27;String&#x27; restGetMessagingModuleIdZammad()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSearchServiceControllerApi();
apiInstance.restGetMessagingModuleIdZammad().then((data) => {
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

<a name="restGetNativePromptTemplateUseCodeZammad"></a>
# **restGetNativePromptTemplateUseCodeZammad**
> &#x27;String&#x27; restGetNativePromptTemplateUseCodeZammad()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSearchServiceControllerApi();
apiInstance.restGetNativePromptTemplateUseCodeZammad().then((data) => {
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

<a name="restGetProductIdZammad"></a>
# **restGetProductIdZammad**
> &#x27;String&#x27; restGetProductIdZammad()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSearchServiceControllerApi();
apiInstance.restGetProductIdZammad().then((data) => {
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

<a name="restGetQueriesGenerationPromptUseCodeZammad"></a>
# **restGetQueriesGenerationPromptUseCodeZammad**
> &#x27;String&#x27; restGetQueriesGenerationPromptUseCodeZammad()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSearchServiceControllerApi();
apiInstance.restGetQueriesGenerationPromptUseCodeZammad().then((data) => {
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

<a name="restGetSearchableSystemsZammad"></a>
# **restGetSearchableSystemsZammad**
> [SearchableSystemMetaData] restGetSearchableSystemsZammad()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSearchServiceControllerApi();
apiInstance.restGetSearchableSystemsZammad().then((data) => {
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

<a name="restIsEnabledZammad"></a>
# **restIsEnabledZammad**
> &#x27;Boolean&#x27; restIsEnabledZammad()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSearchServiceControllerApi();
apiInstance.restIsEnabledZammad().then((data) => {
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

<a name="restNativeSearchZammad"></a>
# **restNativeSearchZammad**
> [SearchResult] restNativeSearchZammad(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSearchServiceControllerApi();
let body = new GeboAiClient.ZammadTicketsSearchFilter(); // ZammadTicketsSearchFilter | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restNativeSearchZammad(body, systemId, nEntryLimit, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ZammadTicketsSearchFilter**](ZammadTicketsSearchFilter.md)|  | 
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

<a name="restSearchZammad"></a>
# **restSearchZammad**
> [SearchResult] restSearchZammad(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.ZammadSearchServiceControllerApi();
let body = new GeboAiClient.SearchQuery(); // SearchQuery | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restSearchZammad(body, systemId, nEntryLimit, opts).then((data) => {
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

