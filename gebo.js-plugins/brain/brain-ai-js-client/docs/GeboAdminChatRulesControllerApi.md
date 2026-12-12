# BrainClient.GeboAdminChatRulesControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**checkSharedRuleConflicts**](GeboAdminChatRulesControllerApi.md#checkSharedRuleConflicts) | **POST** /api/admin/GeboAdminChatRulesController/checkSharedRuleConflicts | 
[**createSharedRule**](GeboAdminChatRulesControllerApi.md#createSharedRule) | **POST** /api/admin/GeboAdminChatRulesController/createSharedRule | 
[**deleteSharedRule**](GeboAdminChatRulesControllerApi.md#deleteSharedRule) | **DELETE** /api/admin/GeboAdminChatRulesController/deleteSharedRule | 
[**getSharedRules**](GeboAdminChatRulesControllerApi.md#getSharedRules) | **GET** /api/admin/GeboAdminChatRulesController/getSharedRules | 
[**updateSharedRule**](GeboAdminChatRulesControllerApi.md#updateSharedRule) | **POST** /api/admin/GeboAdminChatRulesController/updateSharedRule | 

<a name="checkSharedRuleConflicts"></a>
# **checkSharedRuleConflicts**
> [ChatRuleConflict] checkSharedRuleConflicts(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminChatRulesControllerApi();
let body = new BrainClient.GChatRule(); // GChatRule | 

apiInstance.checkSharedRuleConflicts(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GChatRule**](GChatRule.md)|  | 

### Return type

[**[ChatRuleConflict]**](ChatRuleConflict.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="createSharedRule"></a>
# **createSharedRule**
> GChatRule createSharedRule(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminChatRulesControllerApi();
let body = new BrainClient.GChatRule(); // GChatRule | 

apiInstance.createSharedRule(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GChatRule**](GChatRule.md)|  | 

### Return type

[**GChatRule**](GChatRule.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="deleteSharedRule"></a>
# **deleteSharedRule**
> deleteSharedRule(id)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminChatRulesControllerApi();
let id = "id_example"; // String | 

apiInstance.deleteSharedRule(id).then(() => {
  console.log('API called successfully.');
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **String**|  | 

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: Not defined

<a name="getSharedRules"></a>
# **getSharedRules**
> [GChatRule] getSharedRules()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminChatRulesControllerApi();
apiInstance.getSharedRules().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GChatRule]**](GChatRule.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="updateSharedRule"></a>
# **updateSharedRule**
> GChatRule updateSharedRule(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboAdminChatRulesControllerApi();
let body = new BrainClient.GChatRule(); // GChatRule | 

apiInstance.updateSharedRule(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GChatRule**](GChatRule.md)|  | 

### Return type

[**GChatRule**](GChatRule.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

