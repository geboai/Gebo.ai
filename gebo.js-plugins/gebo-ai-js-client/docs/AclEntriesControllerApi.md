# GeboAiClient.AclEntriesControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**decodeAclAliases**](AclEntriesControllerApi.md#decodeAclAliases) | **POST** /api/users/AclEntriesController/decodeAclAliases | 
[**encodeAclEntries**](AclEntriesControllerApi.md#encodeAclEntries) | **POST** /api/users/AclEntriesController/encodeAclEntries | 

<a name="decodeAclAliases"></a>
# **decodeAclAliases**
> AclEntriesView decodeAclAliases(opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.AclEntriesControllerApi();
let opts = { 
  'body': [3.4] // [Number] | 
};
apiInstance.decodeAclAliases(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**[Number]**](Number.md)|  | [optional] 

### Return type

[**AclEntriesView**](AclEntriesView.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="encodeAclEntries"></a>
# **encodeAclEntries**
> [&#x27;Number&#x27;] encodeAclEntries(opts)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.AclEntriesControllerApi();
let opts = { 
  'body': [new GeboAiClient.AclEntryView()] // [AclEntryView] | 
};
apiInstance.encodeAclEntries(opts).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**[AclEntryView]**](AclEntryView.md)|  | [optional] 

### Return type

**[&#x27;Number&#x27;]**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

