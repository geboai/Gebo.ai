# BrainClient.ProviderDealsControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**assignApiKey**](ProviderDealsControllerApi.md#assignApiKey) | **POST** /api/admin/ProviderDealsController/assignApiKey | 
[**createProviderDeal**](ProviderDealsControllerApi.md#createProviderDeal) | **POST** /api/admin/ProviderDealsController/createProviderDeal | 
[**deleteProviderDeal**](ProviderDealsControllerApi.md#deleteProviderDeal) | **POST** /api/admin/ProviderDealsController/deleteProviderDeal | 
[**getConfiguredProviderIds**](ProviderDealsControllerApi.md#getConfiguredProviderIds) | **GET** /api/admin/ProviderDealsController/getConfiguredProviderIds | 
[**getCurrencies**](ProviderDealsControllerApi.md#getCurrencies) | **GET** /api/admin/ProviderDealsController/getCurrencies | 
[**getProviderApiKeys**](ProviderDealsControllerApi.md#getProviderApiKeys) | **GET** /api/admin/ProviderDealsController/getProviderApiKeys | 
[**getProviderCurrency**](ProviderDealsControllerApi.md#getProviderCurrency) | **GET** /api/admin/ProviderDealsController/getProviderCurrency | 
[**getProviderDeal**](ProviderDealsControllerApi.md#getProviderDeal) | **GET** /api/admin/ProviderDealsController/getProviderDeal | 
[**getProviderDealProviderIds**](ProviderDealsControllerApi.md#getProviderDealProviderIds) | **GET** /api/admin/ProviderDealsController/getProviderDealProviderIds | 
[**getProviderDeals**](ProviderDealsControllerApi.md#getProviderDeals) | **GET** /api/admin/ProviderDealsController/getProviderDeals | 
[**getProviderModelPrices**](ProviderDealsControllerApi.md#getProviderModelPrices) | **GET** /api/admin/ProviderDealsController/getProviderModelPrices | 
[**refreshImportedLimits**](ProviderDealsControllerApi.md#refreshImportedLimits) | **POST** /api/admin/ProviderDealsController/refreshImportedLimits | 
[**removeApiKey**](ProviderDealsControllerApi.md#removeApiKey) | **POST** /api/admin/ProviderDealsController/removeApiKey | 
[**updateDescription**](ProviderDealsControllerApi.md#updateDescription) | **POST** /api/admin/ProviderDealsController/updateDescription | 
[**updateFlatConditions**](ProviderDealsControllerApi.md#updateFlatConditions) | **POST** /api/admin/ProviderDealsController/updateFlatConditions | 
[**updateModelPricing**](ProviderDealsControllerApi.md#updateModelPricing) | **POST** /api/admin/ProviderDealsController/updateModelPricing | 
[**updateProviderCurrency**](ProviderDealsControllerApi.md#updateProviderCurrency) | **POST** /api/admin/ProviderDealsController/updateProviderCurrency | 
[**updateSpendingLimits**](ProviderDealsControllerApi.md#updateSpendingLimits) | **POST** /api/admin/ProviderDealsController/updateSpendingLimits | 

<a name="assignApiKey"></a>
# **assignApiKey**
> OperationStatusGProviderDeal assignApiKey(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
let body = new BrainClient.ProviderDealKeyRequest(); // ProviderDealKeyRequest | 

apiInstance.assignApiKey(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ProviderDealKeyRequest**](ProviderDealKeyRequest.md)|  | 

### Return type

[**OperationStatusGProviderDeal**](OperationStatusGProviderDeal.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="createProviderDeal"></a>
# **createProviderDeal**
> OperationStatusGProviderDeal createProviderDeal(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
let body = new BrainClient.CreateProviderDealRequest(); // CreateProviderDealRequest | 

apiInstance.createProviderDeal(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**CreateProviderDealRequest**](CreateProviderDealRequest.md)|  | 

### Return type

[**OperationStatusGProviderDeal**](OperationStatusGProviderDeal.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="deleteProviderDeal"></a>
# **deleteProviderDeal**
> OperationStatusBoolean deleteProviderDeal(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
let body = new BrainClient.ProviderDealKeyRequest(); // ProviderDealKeyRequest | 

apiInstance.deleteProviderDeal(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ProviderDealKeyRequest**](ProviderDealKeyRequest.md)|  | 

### Return type

[**OperationStatusBoolean**](OperationStatusBoolean.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="getConfiguredProviderIds"></a>
# **getConfiguredProviderIds**
> [&#x27;String&#x27;] getConfiguredProviderIds()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
apiInstance.getConfiguredProviderIds().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

**[&#x27;String&#x27;]**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getCurrencies"></a>
# **getCurrencies**
> [GCurrency] getCurrencies()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
apiInstance.getCurrencies().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GCurrency]**](GCurrency.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getProviderApiKeys"></a>
# **getProviderApiKeys**
> OperationStatusListGProviderApiKey getProviderApiKeys(providerId)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
let providerId = "providerId_example"; // String | 

apiInstance.getProviderApiKeys(providerId).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **providerId** | **String**|  | 

### Return type

[**OperationStatusListGProviderApiKey**](OperationStatusListGProviderApiKey.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getProviderCurrency"></a>
# **getProviderCurrency**
> OperationStatusGProviderCurrency getProviderCurrency(providerId)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
let providerId = "providerId_example"; // String | 

apiInstance.getProviderCurrency(providerId).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **providerId** | **String**|  | 

### Return type

[**OperationStatusGProviderCurrency**](OperationStatusGProviderCurrency.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getProviderDeal"></a>
# **getProviderDeal**
> GProviderDeal getProviderDeal(dealId)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
let dealId = "dealId_example"; // String | 

apiInstance.getProviderDeal(dealId).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **dealId** | **String**|  | 

### Return type

[**GProviderDeal**](GProviderDeal.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getProviderDealProviderIds"></a>
# **getProviderDealProviderIds**
> [&#x27;String&#x27;] getProviderDealProviderIds()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
apiInstance.getProviderDealProviderIds().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

**[&#x27;String&#x27;]**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getProviderDeals"></a>
# **getProviderDeals**
> [GProviderDeal] getProviderDeals(opts)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
let opts = { 
  'providerId': "providerId_example" // String | 
};
apiInstance.getProviderDeals(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **providerId** | **String**|  | [optional] 

### Return type

[**[GProviderDeal]**](GProviderDeal.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getProviderModelPrices"></a>
# **getProviderModelPrices**
> OperationStatusListGProviderModelPriceInfo getProviderModelPrices(providerId)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
let providerId = "providerId_example"; // String | 

apiInstance.getProviderModelPrices(providerId).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **providerId** | **String**|  | 

### Return type

[**OperationStatusListGProviderModelPriceInfo**](OperationStatusListGProviderModelPriceInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="refreshImportedLimits"></a>
# **refreshImportedLimits**
> OperationStatusGProviderDeal refreshImportedLimits(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
let body = new BrainClient.ProviderDealKeyRequest(); // ProviderDealKeyRequest | 

apiInstance.refreshImportedLimits(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ProviderDealKeyRequest**](ProviderDealKeyRequest.md)|  | 

### Return type

[**OperationStatusGProviderDeal**](OperationStatusGProviderDeal.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="removeApiKey"></a>
# **removeApiKey**
> OperationStatusGProviderDeal removeApiKey(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
let body = new BrainClient.ProviderDealKeyRequest(); // ProviderDealKeyRequest | 

apiInstance.removeApiKey(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ProviderDealKeyRequest**](ProviderDealKeyRequest.md)|  | 

### Return type

[**OperationStatusGProviderDeal**](OperationStatusGProviderDeal.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateDescription"></a>
# **updateDescription**
> OperationStatusGProviderDeal updateDescription(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
let body = new BrainClient.ProviderDealDescriptionRequest(); // ProviderDealDescriptionRequest | 

apiInstance.updateDescription(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ProviderDealDescriptionRequest**](ProviderDealDescriptionRequest.md)|  | 

### Return type

[**OperationStatusGProviderDeal**](OperationStatusGProviderDeal.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateFlatConditions"></a>
# **updateFlatConditions**
> OperationStatusGProviderDeal updateFlatConditions(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
let body = new BrainClient.ProviderDealFlatConditionsRequest(); // ProviderDealFlatConditionsRequest | 

apiInstance.updateFlatConditions(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ProviderDealFlatConditionsRequest**](ProviderDealFlatConditionsRequest.md)|  | 

### Return type

[**OperationStatusGProviderDeal**](OperationStatusGProviderDeal.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateModelPricing"></a>
# **updateModelPricing**
> OperationStatusGProviderDeal updateModelPricing(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
let body = new BrainClient.ProviderDealModelPricingRequest(); // ProviderDealModelPricingRequest | 

apiInstance.updateModelPricing(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ProviderDealModelPricingRequest**](ProviderDealModelPricingRequest.md)|  | 

### Return type

[**OperationStatusGProviderDeal**](OperationStatusGProviderDeal.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateProviderCurrency"></a>
# **updateProviderCurrency**
> OperationStatusGProviderCurrency updateProviderCurrency(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
let body = new BrainClient.ProviderCurrencyRequest(); // ProviderCurrencyRequest | 

apiInstance.updateProviderCurrency(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ProviderCurrencyRequest**](ProviderCurrencyRequest.md)|  | 

### Return type

[**OperationStatusGProviderCurrency**](OperationStatusGProviderCurrency.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="updateSpendingLimits"></a>
# **updateSpendingLimits**
> OperationStatusGProviderDeal updateSpendingLimits(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.ProviderDealsControllerApi();
let body = new BrainClient.ProviderDealSpendingLimitsRequest(); // ProviderDealSpendingLimitsRequest | 

apiInstance.updateSpendingLimits(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ProviderDealSpendingLimitsRequest**](ProviderDealSpendingLimitsRequest.md)|  | 

### Return type

[**OperationStatusGProviderDeal**](OperationStatusGProviderDeal.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

