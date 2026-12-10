# AclEntriesControllerApi

All URIs are relative to *http://localhost:13018/heimdall*

Method | HTTP request | Description
------------- | ------------- | -------------
[**decodeAclAliases**](AclEntriesControllerApi.md#decodeAclAliases) | **POST** /api/users/AclEntriesController/decodeAclAliases | 
[**encodeAclEntries**](AclEntriesControllerApi.md#encodeAclEntries) | **POST** /api/users/AclEntriesController/encodeAclEntries | 

<a name="decodeAclAliases"></a>
# **decodeAclAliases**
> AclEntriesView decodeAclAliases(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.heimdall.invoker.ApiException;
//import gebo.microservices.api.client.heimdall.api.AclEntriesControllerApi;


AclEntriesControllerApi apiInstance = new AclEntriesControllerApi();
List<Integer> body = Arrays.asList(56); // List<Integer> | 
try {
    AclEntriesView result = apiInstance.decodeAclAliases(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling AclEntriesControllerApi#decodeAclAliases");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**List&lt;Integer&gt;**](Integer.md)|  | [optional]

### Return type

[**AclEntriesView**](AclEntriesView.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="encodeAclEntries"></a>
# **encodeAclEntries**
> List&lt;Integer&gt; encodeAclEntries(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.heimdall.invoker.ApiException;
//import gebo.microservices.api.client.heimdall.api.AclEntriesControllerApi;


AclEntriesControllerApi apiInstance = new AclEntriesControllerApi();
List<AclEntryView> body = Arrays.asList(new AclEntryView()); // List<AclEntryView> | 
try {
    List<Integer> result = apiInstance.encodeAclEntries(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling AclEntriesControllerApi#encodeAclEntries");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**List&lt;AclEntryView&gt;**](AclEntryView.md)|  | [optional]

### Return type

**List&lt;Integer&gt;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

