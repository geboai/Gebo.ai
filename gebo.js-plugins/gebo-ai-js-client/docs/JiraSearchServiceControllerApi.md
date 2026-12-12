# GeboAiClient.JiraSearchServiceControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**restAggregateJira**](JiraSearchServiceControllerApi.md#restAggregateJira) | **POST** /api/users/JiraSearchServiceController/aggregate | 
[**restCreateCustomTemplateParamsMapJira**](JiraSearchServiceControllerApi.md#restCreateCustomTemplateParamsMapJira) | **POST** /api/users/JiraSearchServiceController/createCustomTemplateParamsMap | 
[**restExtractRelatedAnalisysReferencesJira**](JiraSearchServiceControllerApi.md#restExtractRelatedAnalisysReferencesJira) | **POST** /api/users/JiraSearchServiceController/extractRelatedAnalisysReferences | 
[**restFindSystemByIdJira**](JiraSearchServiceControllerApi.md#restFindSystemByIdJira) | **GET** /api/users/JiraSearchServiceController/findSystemById | 
[**restFindSystemBySearchResultJira**](JiraSearchServiceControllerApi.md#restFindSystemBySearchResultJira) | **POST** /api/users/JiraSearchServiceController/findSystemBySearchResult | 
[**restGetCachedCataloguesJira**](JiraSearchServiceControllerApi.md#restGetCachedCataloguesJira) | **GET** /api/users/JiraSearchServiceController/getCachedCatalogues | 
[**restGetCataloguesListSampleJira**](JiraSearchServiceControllerApi.md#restGetCataloguesListSampleJira) | **GET** /api/users/JiraSearchServiceController/getCataloguesListSample | 
[**restGetDescriptionJira**](JiraSearchServiceControllerApi.md#restGetDescriptionJira) | **GET** /api/users/JiraSearchServiceController/getDescription | 
[**restGetIdJira**](JiraSearchServiceControllerApi.md#restGetIdJira) | **GET** /api/users/JiraSearchServiceController/getId | 
[**restGetMessagingModuleIdJira**](JiraSearchServiceControllerApi.md#restGetMessagingModuleIdJira) | **GET** /api/users/JiraSearchServiceController/getMessagingModuleId | 
[**restGetNativePromptTemplateUseCodeJira**](JiraSearchServiceControllerApi.md#restGetNativePromptTemplateUseCodeJira) | **GET** /api/users/JiraSearchServiceController/getNativePromptTemplateUseCode | 
[**restGetProductIdJira**](JiraSearchServiceControllerApi.md#restGetProductIdJira) | **GET** /api/users/JiraSearchServiceController/getProductId | 
[**restGetQueriesGenerationPromptUseCodeJira**](JiraSearchServiceControllerApi.md#restGetQueriesGenerationPromptUseCodeJira) | **GET** /api/users/JiraSearchServiceController/getQueriesGenerationPromptUseCode | 
[**restGetSearchableSystemsJira**](JiraSearchServiceControllerApi.md#restGetSearchableSystemsJira) | **GET** /api/users/JiraSearchServiceController/getSearchableSystems | 
[**restIsEnabledJira**](JiraSearchServiceControllerApi.md#restIsEnabledJira) | **GET** /api/users/JiraSearchServiceController/isEnabled | 
[**restNativeSearchJira**](JiraSearchServiceControllerApi.md#restNativeSearchJira) | **POST** /api/users/JiraSearchServiceController/nativeSearch | 
[**restSearchJira**](JiraSearchServiceControllerApi.md#restSearchJira) | **POST** /api/users/JiraSearchServiceController/search | 

<a name="restAggregateJira"></a>
# **restAggregateJira**
> JiraResultsExtractionData restAggregateJira(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.JiraSearchServiceControllerApi();
let body = new GeboAiClient.AggregateRequestBodyJiraResultsExtractionData(); // AggregateRequestBodyJiraResultsExtractionData | 

apiInstance.restAggregateJira(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**AggregateRequestBodyJiraResultsExtractionData**](AggregateRequestBodyJiraResultsExtractionData.md)|  | 

### Return type

[**JiraResultsExtractionData**](JiraResultsExtractionData.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restCreateCustomTemplateParamsMapJira"></a>
# **restCreateCustomTemplateParamsMapJira**
> {&#x27;String&#x27;: Object} restCreateCustomTemplateParamsMapJira(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.JiraSearchServiceControllerApi();
let body = new GeboAiClient.CustomTemplateParamsRequestBody(); // CustomTemplateParamsRequestBody | 

apiInstance.restCreateCustomTemplateParamsMapJira(body).then((data) => {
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

<a name="restExtractRelatedAnalisysReferencesJira"></a>
# **restExtractRelatedAnalisysReferencesJira**
> SearchResultAnalisysOutcome restExtractRelatedAnalisysReferencesJira(body, systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.JiraSearchServiceControllerApi();
let body = new GeboAiClient.JiraResultsExtractionData(); // JiraResultsExtractionData | 
let systemId = "systemId_example"; // String | 

apiInstance.restExtractRelatedAnalisysReferencesJira(body, systemId).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**JiraResultsExtractionData**](JiraResultsExtractionData.md)|  | 
 **systemId** | **String**|  | 

### Return type

[**SearchResultAnalisysOutcome**](SearchResultAnalisysOutcome.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restFindSystemByIdJira"></a>
# **restFindSystemByIdJira**
> SearchableSystemMetaData restFindSystemByIdJira(systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.JiraSearchServiceControllerApi();
let systemId = "systemId_example"; // String | 

apiInstance.restFindSystemByIdJira(systemId).then((data) => {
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

<a name="restFindSystemBySearchResultJira"></a>
# **restFindSystemBySearchResultJira**
> SearchableSystemMetaData restFindSystemBySearchResultJira(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.JiraSearchServiceControllerApi();
let body = new GeboAiClient.SearchResult(); // SearchResult | 

apiInstance.restFindSystemBySearchResultJira(body).then((data) => {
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

<a name="restGetCachedCataloguesJira"></a>
# **restGetCachedCataloguesJira**
> [CatalogueSample] restGetCachedCataloguesJira(opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.JiraSearchServiceControllerApi();
let opts = { 
  'systemConfigurationCode': "systemConfigurationCode_example" // String | 
};
apiInstance.restGetCachedCataloguesJira(opts).then((data) => {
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

<a name="restGetCataloguesListSampleJira"></a>
# **restGetCataloguesListSampleJira**
> [CatalogueSample] restGetCataloguesListSampleJira(configurationCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.JiraSearchServiceControllerApi();
let configurationCode = "configurationCode_example"; // String | 

apiInstance.restGetCataloguesListSampleJira(configurationCode).then((data) => {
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

<a name="restGetDescriptionJira"></a>
# **restGetDescriptionJira**
> &#x27;String&#x27; restGetDescriptionJira()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.JiraSearchServiceControllerApi();
apiInstance.restGetDescriptionJira().then((data) => {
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

<a name="restGetIdJira"></a>
# **restGetIdJira**
> &#x27;String&#x27; restGetIdJira()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.JiraSearchServiceControllerApi();
apiInstance.restGetIdJira().then((data) => {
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

<a name="restGetMessagingModuleIdJira"></a>
# **restGetMessagingModuleIdJira**
> &#x27;String&#x27; restGetMessagingModuleIdJira()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.JiraSearchServiceControllerApi();
apiInstance.restGetMessagingModuleIdJira().then((data) => {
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

<a name="restGetNativePromptTemplateUseCodeJira"></a>
# **restGetNativePromptTemplateUseCodeJira**
> &#x27;String&#x27; restGetNativePromptTemplateUseCodeJira()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.JiraSearchServiceControllerApi();
apiInstance.restGetNativePromptTemplateUseCodeJira().then((data) => {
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

<a name="restGetProductIdJira"></a>
# **restGetProductIdJira**
> &#x27;String&#x27; restGetProductIdJira()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.JiraSearchServiceControllerApi();
apiInstance.restGetProductIdJira().then((data) => {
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

<a name="restGetQueriesGenerationPromptUseCodeJira"></a>
# **restGetQueriesGenerationPromptUseCodeJira**
> &#x27;String&#x27; restGetQueriesGenerationPromptUseCodeJira()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.JiraSearchServiceControllerApi();
apiInstance.restGetQueriesGenerationPromptUseCodeJira().then((data) => {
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

<a name="restGetSearchableSystemsJira"></a>
# **restGetSearchableSystemsJira**
> [SearchableSystemMetaData] restGetSearchableSystemsJira()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.JiraSearchServiceControllerApi();
apiInstance.restGetSearchableSystemsJira().then((data) => {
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

<a name="restIsEnabledJira"></a>
# **restIsEnabledJira**
> &#x27;Boolean&#x27; restIsEnabledJira()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.JiraSearchServiceControllerApi();
apiInstance.restIsEnabledJira().then((data) => {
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

<a name="restNativeSearchJira"></a>
# **restNativeSearchJira**
> [SearchResult] restNativeSearchJira(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.JiraSearchServiceControllerApi();
let body = new GeboAiClient.JiraIssuesSearchFilter(); // JiraIssuesSearchFilter | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restNativeSearchJira(body, systemId, nEntryLimit, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**JiraIssuesSearchFilter**](JiraIssuesSearchFilter.md)|  | 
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

<a name="restSearchJira"></a>
# **restSearchJira**
> [SearchResult] restSearchJira(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.JiraSearchServiceControllerApi();
let body = new GeboAiClient.SearchQuery(); // SearchQuery | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restSearchJira(body, systemId, nEntryLimit, opts).then((data) => {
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

