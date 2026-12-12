# GeboAiClient.RedmineSearchServiceControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**restAggregateRedmine**](RedmineSearchServiceControllerApi.md#restAggregateRedmine) | **POST** /api/users/RedmineSearchServiceController/aggregate | 
[**restCreateCustomTemplateParamsMapRedmine**](RedmineSearchServiceControllerApi.md#restCreateCustomTemplateParamsMapRedmine) | **POST** /api/users/RedmineSearchServiceController/createCustomTemplateParamsMap | 
[**restExtractRelatedAnalisysReferencesRedmine**](RedmineSearchServiceControllerApi.md#restExtractRelatedAnalisysReferencesRedmine) | **POST** /api/users/RedmineSearchServiceController/extractRelatedAnalisysReferences | 
[**restFindSystemByIdRedmine**](RedmineSearchServiceControllerApi.md#restFindSystemByIdRedmine) | **GET** /api/users/RedmineSearchServiceController/findSystemById | 
[**restFindSystemBySearchResultRedmine**](RedmineSearchServiceControllerApi.md#restFindSystemBySearchResultRedmine) | **POST** /api/users/RedmineSearchServiceController/findSystemBySearchResult | 
[**restGetCachedCataloguesRedmine**](RedmineSearchServiceControllerApi.md#restGetCachedCataloguesRedmine) | **GET** /api/users/RedmineSearchServiceController/getCachedCatalogues | 
[**restGetCataloguesListSampleRedmine**](RedmineSearchServiceControllerApi.md#restGetCataloguesListSampleRedmine) | **GET** /api/users/RedmineSearchServiceController/getCataloguesListSample | 
[**restGetDescriptionRedmine**](RedmineSearchServiceControllerApi.md#restGetDescriptionRedmine) | **GET** /api/users/RedmineSearchServiceController/getDescription | 
[**restGetIdRedmine**](RedmineSearchServiceControllerApi.md#restGetIdRedmine) | **GET** /api/users/RedmineSearchServiceController/getId | 
[**restGetMessagingModuleIdRedmine**](RedmineSearchServiceControllerApi.md#restGetMessagingModuleIdRedmine) | **GET** /api/users/RedmineSearchServiceController/getMessagingModuleId | 
[**restGetNativePromptTemplateUseCodeRedmine**](RedmineSearchServiceControllerApi.md#restGetNativePromptTemplateUseCodeRedmine) | **GET** /api/users/RedmineSearchServiceController/getNativePromptTemplateUseCode | 
[**restGetProductIdRedmine**](RedmineSearchServiceControllerApi.md#restGetProductIdRedmine) | **GET** /api/users/RedmineSearchServiceController/getProductId | 
[**restGetQueriesGenerationPromptUseCodeRedmine**](RedmineSearchServiceControllerApi.md#restGetQueriesGenerationPromptUseCodeRedmine) | **GET** /api/users/RedmineSearchServiceController/getQueriesGenerationPromptUseCode | 
[**restGetSearchableSystemsRedmine**](RedmineSearchServiceControllerApi.md#restGetSearchableSystemsRedmine) | **GET** /api/users/RedmineSearchServiceController/getSearchableSystems | 
[**restIsEnabledRedmine**](RedmineSearchServiceControllerApi.md#restIsEnabledRedmine) | **GET** /api/users/RedmineSearchServiceController/isEnabled | 
[**restNativeSearchRedmine**](RedmineSearchServiceControllerApi.md#restNativeSearchRedmine) | **POST** /api/users/RedmineSearchServiceController/nativeSearch | 
[**restSearchRedmine**](RedmineSearchServiceControllerApi.md#restSearchRedmine) | **POST** /api/users/RedmineSearchServiceController/search | 

<a name="restAggregateRedmine"></a>
# **restAggregateRedmine**
> RedmineResultsExtractionData restAggregateRedmine(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSearchServiceControllerApi();
let body = new GeboAiClient.AggregateRequestBodyRedmineResultsExtractionData(); // AggregateRequestBodyRedmineResultsExtractionData | 

apiInstance.restAggregateRedmine(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**AggregateRequestBodyRedmineResultsExtractionData**](AggregateRequestBodyRedmineResultsExtractionData.md)|  | 

### Return type

[**RedmineResultsExtractionData**](RedmineResultsExtractionData.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restCreateCustomTemplateParamsMapRedmine"></a>
# **restCreateCustomTemplateParamsMapRedmine**
> {&#x27;String&#x27;: Object} restCreateCustomTemplateParamsMapRedmine(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSearchServiceControllerApi();
let body = new GeboAiClient.CustomTemplateParamsRequestBody(); // CustomTemplateParamsRequestBody | 

apiInstance.restCreateCustomTemplateParamsMapRedmine(body).then((data) => {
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

<a name="restExtractRelatedAnalisysReferencesRedmine"></a>
# **restExtractRelatedAnalisysReferencesRedmine**
> SearchResultAnalisysOutcome restExtractRelatedAnalisysReferencesRedmine(body, systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSearchServiceControllerApi();
let body = new GeboAiClient.RedmineResultsExtractionData(); // RedmineResultsExtractionData | 
let systemId = "systemId_example"; // String | 

apiInstance.restExtractRelatedAnalisysReferencesRedmine(body, systemId).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**RedmineResultsExtractionData**](RedmineResultsExtractionData.md)|  | 
 **systemId** | **String**|  | 

### Return type

[**SearchResultAnalisysOutcome**](SearchResultAnalisysOutcome.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restFindSystemByIdRedmine"></a>
# **restFindSystemByIdRedmine**
> SearchableSystemMetaData restFindSystemByIdRedmine(systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSearchServiceControllerApi();
let systemId = "systemId_example"; // String | 

apiInstance.restFindSystemByIdRedmine(systemId).then((data) => {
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

<a name="restFindSystemBySearchResultRedmine"></a>
# **restFindSystemBySearchResultRedmine**
> SearchableSystemMetaData restFindSystemBySearchResultRedmine(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSearchServiceControllerApi();
let body = new GeboAiClient.SearchResult(); // SearchResult | 

apiInstance.restFindSystemBySearchResultRedmine(body).then((data) => {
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

<a name="restGetCachedCataloguesRedmine"></a>
# **restGetCachedCataloguesRedmine**
> [CatalogueSample] restGetCachedCataloguesRedmine(opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSearchServiceControllerApi();
let opts = { 
  'systemConfigurationCode': "systemConfigurationCode_example" // String | 
};
apiInstance.restGetCachedCataloguesRedmine(opts).then((data) => {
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

<a name="restGetCataloguesListSampleRedmine"></a>
# **restGetCataloguesListSampleRedmine**
> [CatalogueSample] restGetCataloguesListSampleRedmine(configurationCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSearchServiceControllerApi();
let configurationCode = "configurationCode_example"; // String | 

apiInstance.restGetCataloguesListSampleRedmine(configurationCode).then((data) => {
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

<a name="restGetDescriptionRedmine"></a>
# **restGetDescriptionRedmine**
> &#x27;String&#x27; restGetDescriptionRedmine()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSearchServiceControllerApi();
apiInstance.restGetDescriptionRedmine().then((data) => {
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

<a name="restGetIdRedmine"></a>
# **restGetIdRedmine**
> &#x27;String&#x27; restGetIdRedmine()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSearchServiceControllerApi();
apiInstance.restGetIdRedmine().then((data) => {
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

<a name="restGetMessagingModuleIdRedmine"></a>
# **restGetMessagingModuleIdRedmine**
> &#x27;String&#x27; restGetMessagingModuleIdRedmine()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSearchServiceControllerApi();
apiInstance.restGetMessagingModuleIdRedmine().then((data) => {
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

<a name="restGetNativePromptTemplateUseCodeRedmine"></a>
# **restGetNativePromptTemplateUseCodeRedmine**
> &#x27;String&#x27; restGetNativePromptTemplateUseCodeRedmine()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSearchServiceControllerApi();
apiInstance.restGetNativePromptTemplateUseCodeRedmine().then((data) => {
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

<a name="restGetProductIdRedmine"></a>
# **restGetProductIdRedmine**
> &#x27;String&#x27; restGetProductIdRedmine()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSearchServiceControllerApi();
apiInstance.restGetProductIdRedmine().then((data) => {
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

<a name="restGetQueriesGenerationPromptUseCodeRedmine"></a>
# **restGetQueriesGenerationPromptUseCodeRedmine**
> &#x27;String&#x27; restGetQueriesGenerationPromptUseCodeRedmine()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSearchServiceControllerApi();
apiInstance.restGetQueriesGenerationPromptUseCodeRedmine().then((data) => {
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

<a name="restGetSearchableSystemsRedmine"></a>
# **restGetSearchableSystemsRedmine**
> [SearchableSystemMetaData] restGetSearchableSystemsRedmine()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSearchServiceControllerApi();
apiInstance.restGetSearchableSystemsRedmine().then((data) => {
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

<a name="restIsEnabledRedmine"></a>
# **restIsEnabledRedmine**
> &#x27;Boolean&#x27; restIsEnabledRedmine()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSearchServiceControllerApi();
apiInstance.restIsEnabledRedmine().then((data) => {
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

<a name="restNativeSearchRedmine"></a>
# **restNativeSearchRedmine**
> [SearchResult] restNativeSearchRedmine(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSearchServiceControllerApi();
let body = new GeboAiClient.RedmineIssuesSearchFilter(); // RedmineIssuesSearchFilter | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restNativeSearchRedmine(body, systemId, nEntryLimit, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**RedmineIssuesSearchFilter**](RedmineIssuesSearchFilter.md)|  | 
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

<a name="restSearchRedmine"></a>
# **restSearchRedmine**
> [SearchResult] restSearchRedmine(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.RedmineSearchServiceControllerApi();
let body = new GeboAiClient.SearchQuery(); // SearchQuery | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restSearchRedmine(body, systemId, nEntryLimit, opts).then((data) => {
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

