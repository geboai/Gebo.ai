# GeboAiClient.GitHubIssuesSearchServiceControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**restAggregateGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restAggregateGitHubIssues) | **POST** /api/users/GitHubIssuesSearchServiceController/aggregate | 
[**restCreateCustomTemplateParamsMapGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restCreateCustomTemplateParamsMapGitHubIssues) | **POST** /api/users/GitHubIssuesSearchServiceController/createCustomTemplateParamsMap | 
[**restExtractRelatedAnalisysReferencesGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restExtractRelatedAnalisysReferencesGitHubIssues) | **POST** /api/users/GitHubIssuesSearchServiceController/extractRelatedAnalisysReferences | 
[**restFindSystemByIdGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restFindSystemByIdGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/findSystemById | 
[**restFindSystemBySearchResultGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restFindSystemBySearchResultGitHubIssues) | **POST** /api/users/GitHubIssuesSearchServiceController/findSystemBySearchResult | 
[**restGetCachedCataloguesGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetCachedCataloguesGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getCachedCatalogues | 
[**restGetCataloguesListSampleGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetCataloguesListSampleGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getCataloguesListSample | 
[**restGetDescriptionGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetDescriptionGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getDescription | 
[**restGetIdGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetIdGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getId | 
[**restGetMessagingModuleIdGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetMessagingModuleIdGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getMessagingModuleId | 
[**restGetNativePromptTemplateUseCodeGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetNativePromptTemplateUseCodeGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getNativePromptTemplateUseCode | 
[**restGetProductIdGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetProductIdGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getProductId | 
[**restGetQueriesGenerationPromptUseCodeGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetQueriesGenerationPromptUseCodeGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getQueriesGenerationPromptUseCode | 
[**restGetSearchableSystemsGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restGetSearchableSystemsGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/getSearchableSystems | 
[**restIsEnabledGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restIsEnabledGitHubIssues) | **GET** /api/users/GitHubIssuesSearchServiceController/isEnabled | 
[**restNativeSearchGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restNativeSearchGitHubIssues) | **POST** /api/users/GitHubIssuesSearchServiceController/nativeSearch | 
[**restSearchGitHubIssues**](GitHubIssuesSearchServiceControllerApi.md#restSearchGitHubIssues) | **POST** /api/users/GitHubIssuesSearchServiceController/search | 

<a name="restAggregateGitHubIssues"></a>
# **restAggregateGitHubIssues**
> GitHubResultsExtractionData restAggregateGitHubIssues(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubIssuesSearchServiceControllerApi();
let body = new GeboAiClient.AggregateRequestBodyGitHubResultsExtractionData(); // AggregateRequestBodyGitHubResultsExtractionData | 

apiInstance.restAggregateGitHubIssues(body).then((data) => {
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

<a name="restCreateCustomTemplateParamsMapGitHubIssues"></a>
# **restCreateCustomTemplateParamsMapGitHubIssues**
> {&#x27;String&#x27;: Object} restCreateCustomTemplateParamsMapGitHubIssues(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubIssuesSearchServiceControllerApi();
let body = new GeboAiClient.CustomTemplateParamsRequestBody(); // CustomTemplateParamsRequestBody | 

apiInstance.restCreateCustomTemplateParamsMapGitHubIssues(body).then((data) => {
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

<a name="restExtractRelatedAnalisysReferencesGitHubIssues"></a>
# **restExtractRelatedAnalisysReferencesGitHubIssues**
> SearchResultAnalisysOutcome restExtractRelatedAnalisysReferencesGitHubIssues(body, systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubIssuesSearchServiceControllerApi();
let body = new GeboAiClient.GitHubResultsExtractionData(); // GitHubResultsExtractionData | 
let systemId = "systemId_example"; // String | 

apiInstance.restExtractRelatedAnalisysReferencesGitHubIssues(body, systemId).then((data) => {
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

<a name="restFindSystemByIdGitHubIssues"></a>
# **restFindSystemByIdGitHubIssues**
> SearchableSystemMetaData restFindSystemByIdGitHubIssues(systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubIssuesSearchServiceControllerApi();
let systemId = "systemId_example"; // String | 

apiInstance.restFindSystemByIdGitHubIssues(systemId).then((data) => {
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

<a name="restFindSystemBySearchResultGitHubIssues"></a>
# **restFindSystemBySearchResultGitHubIssues**
> SearchableSystemMetaData restFindSystemBySearchResultGitHubIssues(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubIssuesSearchServiceControllerApi();
let body = new GeboAiClient.SearchResult(); // SearchResult | 

apiInstance.restFindSystemBySearchResultGitHubIssues(body).then((data) => {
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

<a name="restGetCachedCataloguesGitHubIssues"></a>
# **restGetCachedCataloguesGitHubIssues**
> [CatalogueSample] restGetCachedCataloguesGitHubIssues(opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubIssuesSearchServiceControllerApi();
let opts = { 
  'systemConfigurationCode': "systemConfigurationCode_example" // String | 
};
apiInstance.restGetCachedCataloguesGitHubIssues(opts).then((data) => {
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

<a name="restGetCataloguesListSampleGitHubIssues"></a>
# **restGetCataloguesListSampleGitHubIssues**
> [CatalogueSample] restGetCataloguesListSampleGitHubIssues(configurationCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubIssuesSearchServiceControllerApi();
let configurationCode = "configurationCode_example"; // String | 

apiInstance.restGetCataloguesListSampleGitHubIssues(configurationCode).then((data) => {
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

<a name="restGetDescriptionGitHubIssues"></a>
# **restGetDescriptionGitHubIssues**
> &#x27;String&#x27; restGetDescriptionGitHubIssues()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubIssuesSearchServiceControllerApi();
apiInstance.restGetDescriptionGitHubIssues().then((data) => {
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

<a name="restGetIdGitHubIssues"></a>
# **restGetIdGitHubIssues**
> &#x27;String&#x27; restGetIdGitHubIssues()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubIssuesSearchServiceControllerApi();
apiInstance.restGetIdGitHubIssues().then((data) => {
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

<a name="restGetMessagingModuleIdGitHubIssues"></a>
# **restGetMessagingModuleIdGitHubIssues**
> &#x27;String&#x27; restGetMessagingModuleIdGitHubIssues()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubIssuesSearchServiceControllerApi();
apiInstance.restGetMessagingModuleIdGitHubIssues().then((data) => {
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

<a name="restGetNativePromptTemplateUseCodeGitHubIssues"></a>
# **restGetNativePromptTemplateUseCodeGitHubIssues**
> &#x27;String&#x27; restGetNativePromptTemplateUseCodeGitHubIssues()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubIssuesSearchServiceControllerApi();
apiInstance.restGetNativePromptTemplateUseCodeGitHubIssues().then((data) => {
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

<a name="restGetProductIdGitHubIssues"></a>
# **restGetProductIdGitHubIssues**
> &#x27;String&#x27; restGetProductIdGitHubIssues()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubIssuesSearchServiceControllerApi();
apiInstance.restGetProductIdGitHubIssues().then((data) => {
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

<a name="restGetQueriesGenerationPromptUseCodeGitHubIssues"></a>
# **restGetQueriesGenerationPromptUseCodeGitHubIssues**
> &#x27;String&#x27; restGetQueriesGenerationPromptUseCodeGitHubIssues()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubIssuesSearchServiceControllerApi();
apiInstance.restGetQueriesGenerationPromptUseCodeGitHubIssues().then((data) => {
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

<a name="restGetSearchableSystemsGitHubIssues"></a>
# **restGetSearchableSystemsGitHubIssues**
> [SearchableSystemMetaData] restGetSearchableSystemsGitHubIssues()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubIssuesSearchServiceControllerApi();
apiInstance.restGetSearchableSystemsGitHubIssues().then((data) => {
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

<a name="restIsEnabledGitHubIssues"></a>
# **restIsEnabledGitHubIssues**
> &#x27;Boolean&#x27; restIsEnabledGitHubIssues()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubIssuesSearchServiceControllerApi();
apiInstance.restIsEnabledGitHubIssues().then((data) => {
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

<a name="restNativeSearchGitHubIssues"></a>
# **restNativeSearchGitHubIssues**
> [SearchResult] restNativeSearchGitHubIssues(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubIssuesSearchServiceControllerApi();
let body = new GeboAiClient.GitHubIssuesSearchFilter(); // GitHubIssuesSearchFilter | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restNativeSearchGitHubIssues(body, systemId, nEntryLimit, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GitHubIssuesSearchFilter**](GitHubIssuesSearchFilter.md)|  | 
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

<a name="restSearchGitHubIssues"></a>
# **restSearchGitHubIssues**
> [SearchResult] restSearchGitHubIssues(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubIssuesSearchServiceControllerApi();
let body = new GeboAiClient.SearchQuery(); // SearchQuery | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restSearchGitHubIssues(body, systemId, nEntryLimit, opts).then((data) => {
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

