# GitHubBrowsingControllerApi

All URIs are relative to *http://localhost:13025/github*

Method | HTTP request | Description
------------- | ------------- | -------------
[**browseGitHubPath**](GitHubBrowsingControllerApi.md#browseGitHubPath) | **POST** /api/admin/GitHubBrowsingController/browseGitHubPath | 
[**getGitHubNavigationStatus**](GitHubBrowsingControllerApi.md#getGitHubNavigationStatus) | **POST** /api/admin/GitHubBrowsingController/getGitHubNavigationStatus | 
[**getGitHubRoots**](GitHubBrowsingControllerApi.md#getGitHubRoots) | **GET** /api/admin/GitHubBrowsingController/getGitHubRoots | 

<a name="browseGitHubPath"></a>
# **browseGitHubPath**
> OperationStatusListPathInfo browseGitHubPath(body, systemCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubBrowsingControllerApi;


GitHubBrowsingControllerApi apiInstance = new GitHubBrowsingControllerApi();
BrowseParam body = new BrowseParam(); // BrowseParam | 
String systemCode = "systemCode_example"; // String | 
try {
    OperationStatusListPathInfo result = apiInstance.browseGitHubPath(body, systemCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubBrowsingControllerApi#browseGitHubPath");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**BrowseParam**](BrowseParam.md)|  |
 **systemCode** | **String**|  |

### Return type

[**OperationStatusListPathInfo**](OperationStatusListPathInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="getGitHubNavigationStatus"></a>
# **getGitHubNavigationStatus**
> OperationStatusListVirtualFilesystemNavigationTreeStatus getGitHubNavigationStatus(body, systemCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubBrowsingControllerApi;


GitHubBrowsingControllerApi apiInstance = new GitHubBrowsingControllerApi();
List<VFilesystemReference> body = Arrays.asList(new VFilesystemReference()); // List<VFilesystemReference> | 
String systemCode = "systemCode_example"; // String | 
try {
    OperationStatusListVirtualFilesystemNavigationTreeStatus result = apiInstance.getGitHubNavigationStatus(body, systemCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubBrowsingControllerApi#getGitHubNavigationStatus");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**List&lt;VFilesystemReference&gt;**](VFilesystemReference.md)|  |
 **systemCode** | **String**|  |

### Return type

[**OperationStatusListVirtualFilesystemNavigationTreeStatus**](OperationStatusListVirtualFilesystemNavigationTreeStatus.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="getGitHubRoots"></a>
# **getGitHubRoots**
> OperationStatusListGVirtualFilesystemRoot getGitHubRoots(systemCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.github.invoker.ApiException;
//import gebo.microservices.api.client.github.api.GitHubBrowsingControllerApi;


GitHubBrowsingControllerApi apiInstance = new GitHubBrowsingControllerApi();
String systemCode = "systemCode_example"; // String | 
try {
    OperationStatusListGVirtualFilesystemRoot result = apiInstance.getGitHubRoots(systemCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GitHubBrowsingControllerApi#getGitHubRoots");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **systemCode** | **String**|  |

### Return type

[**OperationStatusListGVirtualFilesystemRoot**](OperationStatusListGVirtualFilesystemRoot.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

