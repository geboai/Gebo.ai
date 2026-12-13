# GeboAiClient.GitHubDiscussionsSearchServiceControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**restAggregateGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restAggregateGitHubDiscussions) | **POST** /api/users/GitHubDiscussionsSearchServiceController/aggregate | 
[**restCreateCustomTemplateParamsMapGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restCreateCustomTemplateParamsMapGitHubDiscussions) | **POST** /api/users/GitHubDiscussionsSearchServiceController/createCustomTemplateParamsMap | 
[**restExtractRelatedAnalisysReferencesGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restExtractRelatedAnalisysReferencesGitHubDiscussions) | **POST** /api/users/GitHubDiscussionsSearchServiceController/extractRelatedAnalisysReferences | 
[**restFindSystemByIdGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restFindSystemByIdGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/findSystemById | 
[**restFindSystemBySearchResultGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restFindSystemBySearchResultGitHubDiscussions) | **POST** /api/users/GitHubDiscussionsSearchServiceController/findSystemBySearchResult | 
[**restGetCachedCataloguesGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetCachedCataloguesGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getCachedCatalogues | 
[**restGetCataloguesListSampleGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetCataloguesListSampleGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getCataloguesListSample | 
[**restGetDescriptionGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetDescriptionGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getDescription | 
[**restGetIdGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetIdGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getId | 
[**restGetMessagingModuleIdGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetMessagingModuleIdGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getMessagingModuleId | 
[**restGetNativePromptTemplateUseCodeGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetNativePromptTemplateUseCodeGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getNativePromptTemplateUseCode | 
[**restGetProductIdGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetProductIdGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getProductId | 
[**restGetQueriesGenerationPromptUseCodeGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetQueriesGenerationPromptUseCodeGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getQueriesGenerationPromptUseCode | 
[**restGetSearchableSystemsGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restGetSearchableSystemsGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/getSearchableSystems | 
[**restIsEnabledGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restIsEnabledGitHubDiscussions) | **GET** /api/users/GitHubDiscussionsSearchServiceController/isEnabled | 
[**restNativeSearchGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restNativeSearchGitHubDiscussions) | **POST** /api/users/GitHubDiscussionsSearchServiceController/nativeSearch | 
[**restSearchGitHubDiscussions**](GitHubDiscussionsSearchServiceControllerApi.md#restSearchGitHubDiscussions) | **POST** /api/users/GitHubDiscussionsSearchServiceController/search | 

<a name="restAggregateGitHubDiscussions"></a>
# **restAggregateGitHubDiscussions**
> GitHubResultsExtractionData restAggregateGitHubDiscussions(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubDiscussionsSearchServiceControllerApi();
let body = new GeboAiClient.AggregateRequestBodyGitHubResultsExtractionData(); // AggregateRequestBodyGitHubResultsExtractionData | 

apiInstance.restAggregateGitHubDiscussions(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**AggregateRequestBodyGitHubResultsExtractionData**](AggregateRequestBodyGitHubResultsExtractionData.md)|  | 

### Return type

[**GitHubResultsExtractionData**](GitHubResultsExtractionData.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restCreateCustomTemplateParamsMapGitHubDiscussions"></a>
# **restCreateCustomTemplateParamsMapGitHubDiscussions**
> {&#x27;String&#x27;: Object} restCreateCustomTemplateParamsMapGitHubDiscussions(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubDiscussionsSearchServiceControllerApi();
let body = new GeboAiClient.CustomTemplateParamsRequestBody(); // CustomTemplateParamsRequestBody | 

apiInstance.restCreateCustomTemplateParamsMapGitHubDiscussions(body).then((data) => {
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

<a name="restExtractRelatedAnalisysReferencesGitHubDiscussions"></a>
# **restExtractRelatedAnalisysReferencesGitHubDiscussions**
> SearchResultAnalisysOutcome restExtractRelatedAnalisysReferencesGitHubDiscussions(body, systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubDiscussionsSearchServiceControllerApi();
let body = new GeboAiClient.GitHubResultsExtractionData(); // GitHubResultsExtractionData | 
let systemId = "systemId_example"; // String | 

apiInstance.restExtractRelatedAnalisysReferencesGitHubDiscussions(body, systemId).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GitHubResultsExtractionData**](GitHubResultsExtractionData.md)|  | 
 **systemId** | **String**|  | 

### Return type

[**SearchResultAnalisysOutcome**](SearchResultAnalisysOutcome.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restFindSystemByIdGitHubDiscussions"></a>
# **restFindSystemByIdGitHubDiscussions**
> SearchableSystemMetaData restFindSystemByIdGitHubDiscussions(systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubDiscussionsSearchServiceControllerApi();
let systemId = "systemId_example"; // String | 

apiInstance.restFindSystemByIdGitHubDiscussions(systemId).then((data) => {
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

<a name="restFindSystemBySearchResultGitHubDiscussions"></a>
# **restFindSystemBySearchResultGitHubDiscussions**
> SearchableSystemMetaData restFindSystemBySearchResultGitHubDiscussions(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubDiscussionsSearchServiceControllerApi();
let body = new GeboAiClient.SearchResult(); // SearchResult | 

apiInstance.restFindSystemBySearchResultGitHubDiscussions(body).then((data) => {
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

<a name="restGetCachedCataloguesGitHubDiscussions"></a>
# **restGetCachedCataloguesGitHubDiscussions**
> [CatalogueSample] restGetCachedCataloguesGitHubDiscussions(opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubDiscussionsSearchServiceControllerApi();
let opts = { 
  'systemConfigurationCode': "systemConfigurationCode_example" // String | 
};
apiInstance.restGetCachedCataloguesGitHubDiscussions(opts).then((data) => {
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

<a name="restGetCataloguesListSampleGitHubDiscussions"></a>
# **restGetCataloguesListSampleGitHubDiscussions**
> [CatalogueSample] restGetCataloguesListSampleGitHubDiscussions(configurationCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubDiscussionsSearchServiceControllerApi();
let configurationCode = "configurationCode_example"; // String | 

apiInstance.restGetCataloguesListSampleGitHubDiscussions(configurationCode).then((data) => {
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

<a name="restGetDescriptionGitHubDiscussions"></a>
# **restGetDescriptionGitHubDiscussions**
> &#x27;String&#x27; restGetDescriptionGitHubDiscussions()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubDiscussionsSearchServiceControllerApi();
apiInstance.restGetDescriptionGitHubDiscussions().then((data) => {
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

<a name="restGetIdGitHubDiscussions"></a>
# **restGetIdGitHubDiscussions**
> &#x27;String&#x27; restGetIdGitHubDiscussions()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubDiscussionsSearchServiceControllerApi();
apiInstance.restGetIdGitHubDiscussions().then((data) => {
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

<a name="restGetMessagingModuleIdGitHubDiscussions"></a>
# **restGetMessagingModuleIdGitHubDiscussions**
> &#x27;String&#x27; restGetMessagingModuleIdGitHubDiscussions()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubDiscussionsSearchServiceControllerApi();
apiInstance.restGetMessagingModuleIdGitHubDiscussions().then((data) => {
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

<a name="restGetNativePromptTemplateUseCodeGitHubDiscussions"></a>
# **restGetNativePromptTemplateUseCodeGitHubDiscussions**
> &#x27;String&#x27; restGetNativePromptTemplateUseCodeGitHubDiscussions()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubDiscussionsSearchServiceControllerApi();
apiInstance.restGetNativePromptTemplateUseCodeGitHubDiscussions().then((data) => {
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

<a name="restGetProductIdGitHubDiscussions"></a>
# **restGetProductIdGitHubDiscussions**
> &#x27;String&#x27; restGetProductIdGitHubDiscussions()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubDiscussionsSearchServiceControllerApi();
apiInstance.restGetProductIdGitHubDiscussions().then((data) => {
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

<a name="restGetQueriesGenerationPromptUseCodeGitHubDiscussions"></a>
# **restGetQueriesGenerationPromptUseCodeGitHubDiscussions**
> &#x27;String&#x27; restGetQueriesGenerationPromptUseCodeGitHubDiscussions()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubDiscussionsSearchServiceControllerApi();
apiInstance.restGetQueriesGenerationPromptUseCodeGitHubDiscussions().then((data) => {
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

<a name="restGetSearchableSystemsGitHubDiscussions"></a>
# **restGetSearchableSystemsGitHubDiscussions**
> [SearchableSystemMetaData] restGetSearchableSystemsGitHubDiscussions()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubDiscussionsSearchServiceControllerApi();
apiInstance.restGetSearchableSystemsGitHubDiscussions().then((data) => {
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

<a name="restIsEnabledGitHubDiscussions"></a>
# **restIsEnabledGitHubDiscussions**
> &#x27;Boolean&#x27; restIsEnabledGitHubDiscussions()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubDiscussionsSearchServiceControllerApi();
apiInstance.restIsEnabledGitHubDiscussions().then((data) => {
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

<a name="restNativeSearchGitHubDiscussions"></a>
# **restNativeSearchGitHubDiscussions**
> [SearchResult] restNativeSearchGitHubDiscussions(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubDiscussionsSearchServiceControllerApi();
let body = new GeboAiClient.GitHubDiscussionsSearchFilter(); // GitHubDiscussionsSearchFilter | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restNativeSearchGitHubDiscussions(body, systemId, nEntryLimit, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GitHubDiscussionsSearchFilter**](GitHubDiscussionsSearchFilter.md)|  | 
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

<a name="restSearchGitHubDiscussions"></a>
# **restSearchGitHubDiscussions**
> [SearchResult] restSearchGitHubDiscussions(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubDiscussionsSearchServiceControllerApi();
let body = new GeboAiClient.SearchQuery(); // SearchQuery | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restSearchGitHubDiscussions(body, systemId, nEntryLimit, opts).then((data) => {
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

