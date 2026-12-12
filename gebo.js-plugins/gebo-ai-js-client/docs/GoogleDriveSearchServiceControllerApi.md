# GeboAiClient.GoogleDriveSearchServiceControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**restAggregateGoogleDrive**](GoogleDriveSearchServiceControllerApi.md#restAggregateGoogleDrive) | **POST** /api/users/GoogleDriveSearchServiceController/aggregate | 
[**restExtractRelatedAnalisysReferencesGoogleDrive**](GoogleDriveSearchServiceControllerApi.md#restExtractRelatedAnalisysReferencesGoogleDrive) | **POST** /api/users/GoogleDriveSearchServiceController/extractRelatedAnalisysReferences | 
[**restFindSystemByIdGoogleDrive**](GoogleDriveSearchServiceControllerApi.md#restFindSystemByIdGoogleDrive) | **GET** /api/users/GoogleDriveSearchServiceController/findSystemById | 
[**restFindSystemBySearchResultGoogleDrive**](GoogleDriveSearchServiceControllerApi.md#restFindSystemBySearchResultGoogleDrive) | **POST** /api/users/GoogleDriveSearchServiceController/findSystemBySearchResult | 
[**restGetCachedCataloguesGoogleDrive**](GoogleDriveSearchServiceControllerApi.md#restGetCachedCataloguesGoogleDrive) | **GET** /api/users/GoogleDriveSearchServiceController/getCachedCatalogues | 
[**restGetCataloguesListSampleGoogleDrive**](GoogleDriveSearchServiceControllerApi.md#restGetCataloguesListSampleGoogleDrive) | **GET** /api/users/GoogleDriveSearchServiceController/getCataloguesListSample | 
[**restGetDescriptionGoogleDrive**](GoogleDriveSearchServiceControllerApi.md#restGetDescriptionGoogleDrive) | **GET** /api/users/GoogleDriveSearchServiceController/getDescription | 
[**restGetIdGoogleDrive**](GoogleDriveSearchServiceControllerApi.md#restGetIdGoogleDrive) | **GET** /api/users/GoogleDriveSearchServiceController/getId | 
[**restGetMessagingModuleIdGoogleDrive**](GoogleDriveSearchServiceControllerApi.md#restGetMessagingModuleIdGoogleDrive) | **GET** /api/users/GoogleDriveSearchServiceController/getMessagingModuleId | 
[**restGetProductIdGoogleDrive**](GoogleDriveSearchServiceControllerApi.md#restGetProductIdGoogleDrive) | **GET** /api/users/GoogleDriveSearchServiceController/getProductId | 
[**restGetQueriesGenerationPromptUseCodeGoogleDrive**](GoogleDriveSearchServiceControllerApi.md#restGetQueriesGenerationPromptUseCodeGoogleDrive) | **GET** /api/users/GoogleDriveSearchServiceController/getQueriesGenerationPromptUseCode | 
[**restGetSearchableSystemsGoogleDrive**](GoogleDriveSearchServiceControllerApi.md#restGetSearchableSystemsGoogleDrive) | **GET** /api/users/GoogleDriveSearchServiceController/getSearchableSystems | 
[**restIsEnabledGoogleDrive**](GoogleDriveSearchServiceControllerApi.md#restIsEnabledGoogleDrive) | **GET** /api/users/GoogleDriveSearchServiceController/isEnabled | 
[**restSearchGoogleDrive**](GoogleDriveSearchServiceControllerApi.md#restSearchGoogleDrive) | **POST** /api/users/GoogleDriveSearchServiceController/search | 

<a name="restAggregateGoogleDrive"></a>
# **restAggregateGoogleDrive**
> GoogleDriveResultsExtractionData restAggregateGoogleDrive(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GoogleDriveSearchServiceControllerApi();
let body = new GeboAiClient.AggregateRequestBodyGoogleDriveResultsExtractionData(); // AggregateRequestBodyGoogleDriveResultsExtractionData | 

apiInstance.restAggregateGoogleDrive(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**AggregateRequestBodyGoogleDriveResultsExtractionData**](AggregateRequestBodyGoogleDriveResultsExtractionData.md)|  | 

### Return type

[**GoogleDriveResultsExtractionData**](GoogleDriveResultsExtractionData.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restExtractRelatedAnalisysReferencesGoogleDrive"></a>
# **restExtractRelatedAnalisysReferencesGoogleDrive**
> SearchResultAnalisysOutcome restExtractRelatedAnalisysReferencesGoogleDrive(body, systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GoogleDriveSearchServiceControllerApi();
let body = new GeboAiClient.GoogleDriveResultsExtractionData(); // GoogleDriveResultsExtractionData | 
let systemId = "systemId_example"; // String | 

apiInstance.restExtractRelatedAnalisysReferencesGoogleDrive(body, systemId).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GoogleDriveResultsExtractionData**](GoogleDriveResultsExtractionData.md)|  | 
 **systemId** | **String**|  | 

### Return type

[**SearchResultAnalisysOutcome**](SearchResultAnalisysOutcome.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="restFindSystemByIdGoogleDrive"></a>
# **restFindSystemByIdGoogleDrive**
> SearchableSystemMetaData restFindSystemByIdGoogleDrive(systemId)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GoogleDriveSearchServiceControllerApi();
let systemId = "systemId_example"; // String | 

apiInstance.restFindSystemByIdGoogleDrive(systemId).then((data) => {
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

<a name="restFindSystemBySearchResultGoogleDrive"></a>
# **restFindSystemBySearchResultGoogleDrive**
> SearchableSystemMetaData restFindSystemBySearchResultGoogleDrive(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GoogleDriveSearchServiceControllerApi();
let body = new GeboAiClient.SearchResult(); // SearchResult | 

apiInstance.restFindSystemBySearchResultGoogleDrive(body).then((data) => {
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

<a name="restGetCachedCataloguesGoogleDrive"></a>
# **restGetCachedCataloguesGoogleDrive**
> [CatalogueSample] restGetCachedCataloguesGoogleDrive(opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GoogleDriveSearchServiceControllerApi();
let opts = { 
  'systemConfigurationCode': "systemConfigurationCode_example" // String | 
};
apiInstance.restGetCachedCataloguesGoogleDrive(opts).then((data) => {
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

<a name="restGetCataloguesListSampleGoogleDrive"></a>
# **restGetCataloguesListSampleGoogleDrive**
> [CatalogueSample] restGetCataloguesListSampleGoogleDrive(configurationCode)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GoogleDriveSearchServiceControllerApi();
let configurationCode = "configurationCode_example"; // String | 

apiInstance.restGetCataloguesListSampleGoogleDrive(configurationCode).then((data) => {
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

<a name="restGetDescriptionGoogleDrive"></a>
# **restGetDescriptionGoogleDrive**
> &#x27;String&#x27; restGetDescriptionGoogleDrive()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GoogleDriveSearchServiceControllerApi();
apiInstance.restGetDescriptionGoogleDrive().then((data) => {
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

<a name="restGetIdGoogleDrive"></a>
# **restGetIdGoogleDrive**
> &#x27;String&#x27; restGetIdGoogleDrive()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GoogleDriveSearchServiceControllerApi();
apiInstance.restGetIdGoogleDrive().then((data) => {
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

<a name="restGetMessagingModuleIdGoogleDrive"></a>
# **restGetMessagingModuleIdGoogleDrive**
> &#x27;String&#x27; restGetMessagingModuleIdGoogleDrive()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GoogleDriveSearchServiceControllerApi();
apiInstance.restGetMessagingModuleIdGoogleDrive().then((data) => {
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

<a name="restGetProductIdGoogleDrive"></a>
# **restGetProductIdGoogleDrive**
> &#x27;String&#x27; restGetProductIdGoogleDrive()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GoogleDriveSearchServiceControllerApi();
apiInstance.restGetProductIdGoogleDrive().then((data) => {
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

<a name="restGetQueriesGenerationPromptUseCodeGoogleDrive"></a>
# **restGetQueriesGenerationPromptUseCodeGoogleDrive**
> &#x27;String&#x27; restGetQueriesGenerationPromptUseCodeGoogleDrive()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GoogleDriveSearchServiceControllerApi();
apiInstance.restGetQueriesGenerationPromptUseCodeGoogleDrive().then((data) => {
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

<a name="restGetSearchableSystemsGoogleDrive"></a>
# **restGetSearchableSystemsGoogleDrive**
> [SearchableSystemMetaData] restGetSearchableSystemsGoogleDrive()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GoogleDriveSearchServiceControllerApi();
apiInstance.restGetSearchableSystemsGoogleDrive().then((data) => {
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

<a name="restIsEnabledGoogleDrive"></a>
# **restIsEnabledGoogleDrive**
> &#x27;Boolean&#x27; restIsEnabledGoogleDrive()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GoogleDriveSearchServiceControllerApi();
apiInstance.restIsEnabledGoogleDrive().then((data) => {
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

<a name="restSearchGoogleDrive"></a>
# **restSearchGoogleDrive**
> [SearchResult] restSearchGoogleDrive(body, systemId, nEntryLimit, opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.GoogleDriveSearchServiceControllerApi();
let body = new GeboAiClient.SearchQuery(); // SearchQuery | 
let systemId = "systemId_example"; // String | 
let nEntryLimit = 56; // Number | 
let opts = { 
  'connectTimeoutMillis': 56, // Number | 
  'readTimeoutMillis': 56, // Number | 
  'retries': 56 // Number | 
};
apiInstance.restSearchGoogleDrive(body, systemId, nEntryLimit, opts).then((data) => {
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

