# BrainClient.GeboChatRulesControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**checkRuleConflicts**](GeboChatRulesControllerApi.md#checkRuleConflicts) | **POST** /api/users/GeboChatRulesController/checkRuleConflicts | 
[**createRule**](GeboChatRulesControllerApi.md#createRule) | **POST** /api/users/GeboChatRulesController/createRule | 
[**deleteRule**](GeboChatRulesControllerApi.md#deleteRule) | **DELETE** /api/users/GeboChatRulesController/deleteRule | 
[**getChatRules**](GeboChatRulesControllerApi.md#getChatRules) | **GET** /api/users/GeboChatRulesController/getChatRules | 
[**getMyRules**](GeboChatRulesControllerApi.md#getMyRules) | **GET** /api/users/GeboChatRulesController/getMyRules | 
[**getSharedRulesAppliedToMe**](GeboChatRulesControllerApi.md#getSharedRulesAppliedToMe) | **GET** /api/users/GeboChatRulesController/getSharedRulesAppliedToMe | 
[**proposeRules**](GeboChatRulesControllerApi.md#proposeRules) | **GET** /api/users/GeboChatRulesController/proposeRules | 
[**updateRule**](GeboChatRulesControllerApi.md#updateRule) | **POST** /api/users/GeboChatRulesController/updateRule | 

<a name="checkRuleConflicts"></a>
# **checkRuleConflicts**
> [ChatRuleConflict] checkRuleConflicts(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatRulesControllerApi();
let body = new BrainClient.GChatRule(); // GChatRule | 

apiInstance.checkRuleConflicts(body).then((data) => {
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

<a name="createRule"></a>
# **createRule**
> GChatRule createRule(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatRulesControllerApi();
let body = new BrainClient.GChatRule(); // GChatRule | 

apiInstance.createRule(body).then((data) => {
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

<a name="deleteRule"></a>
# **deleteRule**
> deleteRule(id)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatRulesControllerApi();
let id = "id_example"; // String | 

apiInstance.deleteRule(id).then(() => {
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

<a name="getChatRules"></a>
# **getChatRules**
> [GChatRule] getChatRules(userChatContextCode)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatRulesControllerApi();
let userChatContextCode = "userChatContextCode_example"; // String | 

apiInstance.getChatRules(userChatContextCode).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **userChatContextCode** | **String**|  | 

### Return type

[**[GChatRule]**](GChatRule.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getMyRules"></a>
# **getMyRules**
> [GChatRule] getMyRules()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatRulesControllerApi();
apiInstance.getMyRules().then((data) => {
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

<a name="getSharedRulesAppliedToMe"></a>
# **getSharedRulesAppliedToMe**
> [GChatRule] getSharedRulesAppliedToMe()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatRulesControllerApi();
apiInstance.getSharedRulesAppliedToMe().then((data) => {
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

<a name="proposeRules"></a>
# **proposeRules**
> [&#x27;String&#x27;] proposeRules(userChatContextCode, requestId)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatRulesControllerApi();
let userChatContextCode = "userChatContextCode_example"; // String | 
let requestId = "requestId_example"; // String | 

apiInstance.proposeRules(userChatContextCode, requestId).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **userChatContextCode** | **String**|  | 
 **requestId** | **String**|  | 

### Return type

**[&#x27;String&#x27;]**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="updateRule"></a>
# **updateRule**
> GChatRule updateRule(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboChatRulesControllerApi();
let body = new BrainClient.GChatRule(); // GChatRule | 

apiInstance.updateRule(body).then((data) => {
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

