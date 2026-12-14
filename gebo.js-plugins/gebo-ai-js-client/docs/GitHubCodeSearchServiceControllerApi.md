# GeboAiClient.GitHubCodeSearchServiceControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**restAggregateGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restAggregateGitHubCode) | **POST** /api/users/GitHubCodeSearchServiceController/aggregate | 
[**restCreateCustomTemplateParamsMapGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restCreateCustomTemplateParamsMapGitHubCode) | **POST** /api/users/GitHubCodeSearchServiceController/createCustomTemplateParamsMap | 
[**restExtractRelatedAnalisysReferencesGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restExtractRelatedAnalisysReferencesGitHubCode) | **POST** /api/users/GitHubCodeSearchServiceController/extractRelatedAnalisysReferences | 
[**restFindSystemByIdGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restFindSystemByIdGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/findSystemById | 
[**restFindSystemBySearchResultGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restFindSystemBySearchResultGitHubCode) | **POST** /api/users/GitHubCodeSearchServiceController/findSystemBySearchResult | 
[**restGetCachedCataloguesGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetCachedCataloguesGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getCachedCatalogues | 
[**restGetCataloguesListSampleGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetCataloguesListSampleGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getCataloguesListSample | 
[**restGetDescriptionGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetDescriptionGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getDescription | 
[**restGetIdGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetIdGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getId | 
[**restGetMessagingModuleIdGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetMessagingModuleIdGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getMessagingModuleId | 
[**restGetNativePromptTemplateUseCodeGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetNativePromptTemplateUseCodeGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getNativePromptTemplateUseCode | 
[**restGetProductIdGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetProductIdGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getProductId | 
[**restGetQueriesGenerationPromptUseCodeGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetQueriesGenerationPromptUseCodeGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getQueriesGenerationPromptUseCode | 
[**restGetSearchableSystemsGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restGetSearchableSystemsGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/getSearchableSystems | 
[**restIsEnabledGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restIsEnabledGitHubCode) | **GET** /api/users/GitHubCodeSearchServiceController/isEnabled | 
[**restNativeSearchGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restNativeSearchGitHubCode) | **POST** /api/users/GitHubCodeSearchServiceController/nativeSearch | 
[**restSearchGitHubCode**](GitHubCodeSearchServiceControllerApi.md#restSearchGitHubCode) | **POST** /api/users/GitHubCodeSearchServiceController/search | 

<a name="restAggregateGitHubCode"></a>
# **restAggregateGitHubCode**
> GitHubResultsExtractionData restAggregateGitHubCode(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubCodeSearchServiceControllerApi();
let body = new GeboAiClient.AggregateRequestBodyGitHubResultsExtractionData(); // AggregateRequestBodyGitHubResultsExtractionData | 

apiInstance.restAggregateGitHubCode(body).then((data) => {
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

<a name="restCreateCustomTemplateParamsMapGitHubCode"></a>
# **restCreateCustomTemplateParamsMapGitHubCode**
> {&#x27;String&#x27;: Object} restCreateCustomTemplateParamsMapGitHubCode(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubCodeSearchServiceControllerApi();
let body = new GeboAiClient.CustomTemplateParamsRequestBody(); // CustomTemplateParamsRequestBody | 

apiInstance.restCreateCustomTemplateParamsMapGitHubCode(body).then((data) => {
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

<a name="restExtractRelatedAnalisysReferencesGitHubCode"></a>
# **restExtractRelatedAnalisysReferencesGitHubCode**
> SearchResultAnalisysOutcome restExtractRelatedAnalisysReferencesGitHubCode(body, systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubCodeSearchServiceControllerApi();
let body = new GeboAiClient.GitHubResultsExtractionData(); // GitHubResultsExtractionData | 
let systemId = "systemId_example"; // String | 

apiInstance.restExtractRelatedAnalisysReferencesGitHubCode(body, systemId).then((data) => {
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

<a name="restFindSystemByIdGitHubCode"></a>
# **restFindSystemByIdGitHubCode**
> SearchableSystemMetaData restFindSystemByIdGitHubCode(systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubCodeSearchServiceControllerApi();
let systemId = "systemId_example"; // String | 

apiInstance.restFindSystemByIdGitHubCode(systemId).then((data) => {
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

<a name="restFindSystemBySearchResultGitHubCode"></a>
# **restFindSystemBySearchResultGitHubCode**
> SearchableSystemMetaData restFindSystemBySearchResultGitHubCode(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubCodeSearchServiceControllerApi();
let body = new GeboAiClient.SearchResult(); // SearchResult | 

apiInstance.restFindSystemBySearchResultGitHubCode(body).then((data) => {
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

<a name="restGetCachedCataloguesGitHubCode"></a>
# **restGetCachedCataloguesGitHubCode**
> [CatalogueSample] restGetCachedCataloguesGitHubCode(opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubCodeSearchServiceControllerApi();
let opts = { 
  'systemConfigurationCode': "systemConfigurationCode_example" // String | 
};
apiInstance.restGetCachedCataloguesGitHubCode(opts).then((data) => {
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

<a name="restGetCataloguesListSampleGitHubCode"></a>
# **restGetCataloguesListSampleGitHubCode**
> [CatalogueSample] restGetCataloguesListSampleGitHubCode(configurationCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubCodeSearchServiceControllerApi();
let configurationCode = "configurationCode_example"; // String | 

apiInstance.restGetCataloguesListSampleGitHubCode(configurationCode).then((data) => {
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

<a name="restGetDescriptionGitHubCode"></a>
# **restGetDescriptionGitHubCode**
> &#x27;String&#x27; restGetDescriptionGitHubCode()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubCodeSearchServiceControllerApi();
apiInstance.restGetDescriptionGitHubCode().then((data) => {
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

<a name="restGetIdGitHubCode"></a>
# **restGetIdGitHubCode**
> &#x27;String&#x27; restGetIdGitHubCode()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubCodeSearchServiceControllerApi();
apiInstance.restGetIdGitHubCode().then((data) => {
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

<a name="restGetMessagingModuleIdGitHubCode"></a>
# **restGetMessagingModuleIdGitHubCode**
> &#x27;String&#x27; restGetMessagingModuleIdGitHubCode()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubCodeSearchServiceControllerApi();
apiInstance.restGetMessagingModuleIdGitHubCode().then((data) => {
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

<a name="restGetNativePromptTemplateUseCodeGitHubCode"></a>
# **restGetNativePromptTemplateUseCodeGitHubCode**
> &#x27;String&#x27; restGetNativePromptTemplateUseCodeGitHubCode()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubCodeSearchServiceControllerApi();
apiInstance.restGetNativePromptTemplateUseCodeGitHubCode().then((data) => {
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

<a name="restGetProductIdGitHubCode"></a>
# **restGetProductIdGitHubCode**
> &#x27;String&#x27; restGetProductIdGitHubCode()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubCodeSearchServiceControllerApi();
apiInstance.restGetProductIdGitHubCode().then((data) => {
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

<a name="restGetQueriesGenerationPromptUseCodeGitHubCode"></a>
# **restGetQueriesGenerationPromptUseCodeGitHubCode**
> &#x27;String&#x27; restGetQueriesGenerationPromptUseCodeGitHubCode()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubCodeSearchServiceControllerApi();
apiInstance.restGetQueriesGenerationPromptUseCodeGitHubCode().then((data) => {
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

<a name="restGetSearchableSystemsGitHubCode"></a>
# **restGetSearchableSystemsGitHubCode**
> [SearchableSystemMetaData] restGetSearchableSystemsGitHubCode()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubCodeSearchServiceControllerApi();
apiInstance.restGetSearchableSystemsGitHubCode().then((data) => {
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

<a name="restIsEnabledGitHubCode"></a>
# **restIsEnabledGitHubCode**
> &#x27;Boolean&#x27; restIsEnabledGitHubCode()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubCodeSearchServiceControllerApi();
apiInstance.restIsEnabledGitHubCode().then((data) => {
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

<a name="restNativeSearchGitHubCode"></a>
# **restNativeSearchGitHubCode**
> [SearchResult] restNativeSearchGitHubCode(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubCodeSearchServiceControllerApi();
let body = new GeboAiClient.GitHubCodeSearchFilter(); // GitHubCodeSearchFilter | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restNativeSearchGitHubCode(body, systemId, nEntryLimit, opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GitHubCodeSearchFilter**](GitHubCodeSearchFilter.md)|  | 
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

<a name="restSearchGitHubCode"></a>
# **restSearchGitHubCode**
> [SearchResult] restSearchGitHubCode(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GitHubCodeSearchServiceControllerApi();
let body = new GeboAiClient.SearchQuery(); // SearchQuery | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restSearchGitHubCode(body, systemId, nEntryLimit, opts).then((data) => {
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

