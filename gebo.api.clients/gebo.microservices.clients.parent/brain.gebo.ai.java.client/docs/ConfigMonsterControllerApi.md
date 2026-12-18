# ConfigMonsterControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**createConfigMonsterChat**](ConfigMonsterControllerApi.md#createConfigMonsterChat) | **POST** /api/admin/ConfigMonsterController/createConfigMonsterChat | 
[**getConfigMonsterPipelines**](ConfigMonsterControllerApi.md#getConfigMonsterPipelines) | **GET** /api/admin/ConfigMonsterController/getConfigMonsterPipelines | 
[**getMyConfigMonsterChats**](ConfigMonsterControllerApi.md#getMyConfigMonsterChats) | **GET** /api/admin/ConfigMonsterController/getMyConfigMonsterChats | 

<a name="createConfigMonsterChat"></a>
# **createConfigMonsterChat**
> GUserChatInfo createConfigMonsterChat(pipelineId)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.ConfigMonsterControllerApi;


ConfigMonsterControllerApi apiInstance = new ConfigMonsterControllerApi();
String pipelineId = "pipelineId_example"; // String | 
try {
    GUserChatInfo result = apiInstance.createConfigMonsterChat(pipelineId);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling ConfigMonsterControllerApi#createConfigMonsterChat");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **pipelineId** | **String**|  |

### Return type

[**GUserChatInfo**](GUserChatInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getConfigMonsterPipelines"></a>
# **getConfigMonsterPipelines**
> List&lt;ConfigMonsterPipelineInfo&gt; getConfigMonsterPipelines()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.ConfigMonsterControllerApi;


ConfigMonsterControllerApi apiInstance = new ConfigMonsterControllerApi();
try {
    List<ConfigMonsterPipelineInfo> result = apiInstance.getConfigMonsterPipelines();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling ConfigMonsterControllerApi#getConfigMonsterPipelines");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**List&lt;ConfigMonsterPipelineInfo&gt;**](ConfigMonsterPipelineInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getMyConfigMonsterChats"></a>
# **getMyConfigMonsterChats**
> List&lt;GUserChatInfo&gt; getMyConfigMonsterChats()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.ConfigMonsterControllerApi;


ConfigMonsterControllerApi apiInstance = new ConfigMonsterControllerApi();
try {
    List<GUserChatInfo> result = apiInstance.getMyConfigMonsterChats();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling ConfigMonsterControllerApi#getMyConfigMonsterChats");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**List&lt;GUserChatInfo&gt;**](GUserChatInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

