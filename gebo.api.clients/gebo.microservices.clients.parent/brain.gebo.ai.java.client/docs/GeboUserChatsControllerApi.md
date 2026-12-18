# GeboUserChatsControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**branchChat**](GeboUserChatsControllerApi.md#branchChat) | **POST** /api/users/GeboUserChatsController/branchChat | 
[**changeChatDescription**](GeboUserChatsControllerApi.md#changeChatDescription) | **POST** /api/users/GeboUserChatsController/changeChatDescription | 
[**createCleanChatByChatProfileCode**](GeboUserChatsControllerApi.md#createCleanChatByChatProfileCode) | **GET** /api/users/GeboUserChatsController/createCleanChatByChatProfileCode | 
[**createCleanChatByDefaultModel**](GeboUserChatsControllerApi.md#createCleanChatByDefaultModel) | **GET** /api/users/GeboUserChatsController/createCleanChatByDefaultModel | 
[**createCleanChatByModelCode**](GeboUserChatsControllerApi.md#createCleanChatByModelCode) | **GET** /api/users/GeboUserChatsController/createCleanChatByModelCode | 
[**deleteChat**](GeboUserChatsControllerApi.md#deleteChat) | **DELETE** /api/users/GeboUserChatsController/deleteChat | 
[**exportResponse2file**](GeboUserChatsControllerApi.md#exportResponse2file) | **GET** /api/users/GeboUserChatsController/exportResponse2file | 
[**getAnswerFeedbacks**](GeboUserChatsControllerApi.md#getAnswerFeedbacks) | **GET** /api/users/GeboUserChatsController/getAnswerFeedbacks | 
[**getChatHistory**](GeboUserChatsControllerApi.md#getChatHistory) | **GET** /api/users/GeboUserChatsController/getChatHistory | 
[**getChatInfosByCode**](GeboUserChatsControllerApi.md#getChatInfosByCode) | **GET** /api/users/GeboUserChatsController/getChatInfosByCode | 
[**getChatInfosByQbe**](GeboUserChatsControllerApi.md#getChatInfosByQbe) | **POST** /api/users/GeboUserChatsController/getChatInfosByQbe | 
[**getMyChats**](GeboUserChatsControllerApi.md#getMyChats) | **GET** /api/users/GeboUserChatsController/getMyChats | 
[**getMyChatsByContextCode**](GeboUserChatsControllerApi.md#getMyChatsByContextCode) | **GET** /api/users/GeboUserChatsController/getMyChatsByContextCode | 
[**getMyChatsPaged**](GeboUserChatsControllerApi.md#getMyChatsPaged) | **GET** /api/users/GeboUserChatsController/getMyChatsPaged | 
[**getUIConfig**](GeboUserChatsControllerApi.md#getUIConfig) | **GET** /api/users/GeboUserChatsController/getUIConfig | 
[**isMinimalLLMSSetupDone**](GeboUserChatsControllerApi.md#isMinimalLLMSSetupDone) | **GET** /api/users/GeboUserChatsController/isMinimalLLMSSetupDone | 
[**removeAnswerFeedback**](GeboUserChatsControllerApi.md#removeAnswerFeedback) | **DELETE** /api/users/GeboUserChatsController/removeAnswerFeedback | 
[**searchMyChats**](GeboUserChatsControllerApi.md#searchMyChats) | **GET** /api/users/GeboUserChatsController/searchMyChats | 
[**setAnswerFeedback**](GeboUserChatsControllerApi.md#setAnswerFeedback) | **POST** /api/users/GeboUserChatsController/setAnswerFeedback | 
[**suggestChatDescription**](GeboUserChatsControllerApi.md#suggestChatDescription) | **GET** /api/users/GeboUserChatsController/suggestChatDescription | 

<a name="branchChat"></a>
# **branchChat**
> GUserChatInfo branchChat(userChatContextCode, requestId)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
String userChatContextCode = "userChatContextCode_example"; // String | 
String requestId = "requestId_example"; // String | 
try {
    GUserChatInfo result = apiInstance.branchChat(userChatContextCode, requestId);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#branchChat");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **userChatContextCode** | **String**|  |
 **requestId** | **String**|  |

### Return type

[**GUserChatInfo**](GUserChatInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="changeChatDescription"></a>
# **changeChatDescription**
> GLookupEntry changeChatDescription(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
GLookupEntry body = new GLookupEntry(); // GLookupEntry | 
try {
    GLookupEntry result = apiInstance.changeChatDescription(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#changeChatDescription");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**GLookupEntry**](GLookupEntry.md)|  |

### Return type

[**GLookupEntry**](GLookupEntry.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="createCleanChatByChatProfileCode"></a>
# **createCleanChatByChatProfileCode**
> GUserChatInfo createCleanChatByChatProfileCode(chatProfileCode, contextCode, pipelineCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
String chatProfileCode = "chatProfileCode_example"; // String | 
String contextCode = "contextCode_example"; // String | 
String pipelineCode = "pipelineCode_example"; // String | 
try {
    GUserChatInfo result = apiInstance.createCleanChatByChatProfileCode(chatProfileCode, contextCode, pipelineCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#createCleanChatByChatProfileCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **chatProfileCode** | **String**|  |
 **contextCode** | **String**|  | [optional]
 **pipelineCode** | **String**|  | [optional]

### Return type

[**GUserChatInfo**](GUserChatInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="createCleanChatByDefaultModel"></a>
# **createCleanChatByDefaultModel**
> GUserChatInfo createCleanChatByDefaultModel(pipelineCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
String pipelineCode = "pipelineCode_example"; // String | 
try {
    GUserChatInfo result = apiInstance.createCleanChatByDefaultModel(pipelineCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#createCleanChatByDefaultModel");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **pipelineCode** | **String**|  | [optional]

### Return type

[**GUserChatInfo**](GUserChatInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="createCleanChatByModelCode"></a>
# **createCleanChatByModelCode**
> GUserChatInfo createCleanChatByModelCode(modelCode, pipelineCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
String modelCode = "modelCode_example"; // String | 
String pipelineCode = "pipelineCode_example"; // String | 
try {
    GUserChatInfo result = apiInstance.createCleanChatByModelCode(modelCode, pipelineCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#createCleanChatByModelCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **modelCode** | **String**|  |
 **pipelineCode** | **String**|  | [optional]

### Return type

[**GUserChatInfo**](GUserChatInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="deleteChat"></a>
# **deleteChat**
> deleteChat(userChatContextCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
String userChatContextCode = "userChatContextCode_example"; // String | 
try {
    apiInstance.deleteChat(userChatContextCode);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#deleteChat");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **userChatContextCode** | **String**|  |

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: Not defined

<a name="exportResponse2file"></a>
# **exportResponse2file**
> exportResponse2file(userContextCode, responseId, format)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
String userContextCode = "userContextCode_example"; // String | 
String responseId = "responseId_example"; // String | 
String format = "format_example"; // String | 
try {
    apiInstance.exportResponse2file(userContextCode, responseId, format);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#exportResponse2file");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **userContextCode** | **String**|  |
 **responseId** | **String**|  |
 **format** | **String**|  | [enum: EXCEL, WORD, PDF]

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: Not defined

<a name="getAnswerFeedbacks"></a>
# **getAnswerFeedbacks**
> List&lt;GChatAnswerFeedback&gt; getAnswerFeedbacks(userChatContextCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
String userChatContextCode = "userChatContextCode_example"; // String | 
try {
    List<GChatAnswerFeedback> result = apiInstance.getAnswerFeedbacks(userChatContextCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#getAnswerFeedbacks");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **userChatContextCode** | **String**|  |

### Return type

[**List&lt;GChatAnswerFeedback&gt;**](GChatAnswerFeedback.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getChatHistory"></a>
# **getChatHistory**
> UserChatHistory getChatHistory(code)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
String code = "code_example"; // String | 
try {
    UserChatHistory result = apiInstance.getChatHistory(code);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#getChatHistory");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **code** | **String**|  |

### Return type

[**UserChatHistory**](UserChatHistory.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getChatInfosByCode"></a>
# **getChatInfosByCode**
> GUserChatInfo getChatInfosByCode(id)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
String id = "id_example"; // String | 
try {
    GUserChatInfo result = apiInstance.getChatInfosByCode(id);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#getChatInfosByCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **String**|  |

### Return type

[**GUserChatInfo**](GUserChatInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getChatInfosByQbe"></a>
# **getChatInfosByQbe**
> PageGUserChatInfo getChatInfosByQbe(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
ChatInfosByQbeParam body = new ChatInfosByQbeParam(); // ChatInfosByQbeParam | 
try {
    PageGUserChatInfo result = apiInstance.getChatInfosByQbe(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#getChatInfosByQbe");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**ChatInfosByQbeParam**](ChatInfosByQbeParam.md)|  |

### Return type

[**PageGUserChatInfo**](PageGUserChatInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="getMyChats"></a>
# **getMyChats**
> List&lt;GUserChatInfo&gt; getMyChats()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
try {
    List<GUserChatInfo> result = apiInstance.getMyChats();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#getMyChats");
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

<a name="getMyChatsByContextCode"></a>
# **getMyChatsByContextCode**
> List&lt;GUserChatInfo&gt; getMyChatsByContextCode(contextCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
String contextCode = "contextCode_example"; // String | 
try {
    List<GUserChatInfo> result = apiInstance.getMyChatsByContextCode(contextCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#getMyChatsByContextCode");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **contextCode** | **String**|  |

### Return type

[**List&lt;GUserChatInfo&gt;**](GUserChatInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getMyChatsPaged"></a>
# **getMyChatsPaged**
> PageGUserChatInfo getMyChatsPaged(page, pageSize)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
Integer page = 56; // Integer | 
Integer pageSize = 56; // Integer | 
try {
    PageGUserChatInfo result = apiInstance.getMyChatsPaged(page, pageSize);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#getMyChatsPaged");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **page** | **Integer**|  |
 **pageSize** | **Integer**|  |

### Return type

[**PageGUserChatInfo**](PageGUserChatInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getUIConfig"></a>
# **getUIConfig**
> ChatUIOptions getUIConfig()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
try {
    ChatUIOptions result = apiInstance.getUIConfig();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#getUIConfig");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**ChatUIOptions**](ChatUIOptions.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="isMinimalLLMSSetupDone"></a>
# **isMinimalLLMSSetupDone**
> Boolean isMinimalLLMSSetupDone()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
try {
    Boolean result = apiInstance.isMinimalLLMSSetupDone();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#isMinimalLLMSSetupDone");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

**Boolean**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="removeAnswerFeedback"></a>
# **removeAnswerFeedback**
> removeAnswerFeedback(userChatContextCode, requestId)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
String userChatContextCode = "userChatContextCode_example"; // String | 
String requestId = "requestId_example"; // String | 
try {
    apiInstance.removeAnswerFeedback(userChatContextCode, requestId);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#removeAnswerFeedback");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **userChatContextCode** | **String**|  |
 **requestId** | **String**|  |

### Return type

null (empty response body)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: Not defined

<a name="searchMyChats"></a>
# **searchMyChats**
> PageGUserChatInfo searchMyChats(page, pageSize, text)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
Integer page = 56; // Integer | 
Integer pageSize = 56; // Integer | 
String text = "text_example"; // String | 
try {
    PageGUserChatInfo result = apiInstance.searchMyChats(page, pageSize, text);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#searchMyChats");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **page** | **Integer**|  |
 **pageSize** | **Integer**|  |
 **text** | **String**|  | [optional]

### Return type

[**PageGUserChatInfo**](PageGUserChatInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="setAnswerFeedback"></a>
# **setAnswerFeedback**
> GChatAnswerFeedback setAnswerFeedback(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
AnswerFeedbackRequest body = new AnswerFeedbackRequest(); // AnswerFeedbackRequest | 
try {
    GChatAnswerFeedback result = apiInstance.setAnswerFeedback(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#setAnswerFeedback");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**AnswerFeedbackRequest**](AnswerFeedbackRequest.md)|  |

### Return type

[**GChatAnswerFeedback**](GChatAnswerFeedback.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="suggestChatDescription"></a>
# **suggestChatDescription**
> GUserChatInfo suggestChatDescription(userChatContextCode)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.brain.invoker.ApiException;
//import gebo.microservices.api.client.brain.api.GeboUserChatsControllerApi;


GeboUserChatsControllerApi apiInstance = new GeboUserChatsControllerApi();
String userChatContextCode = "userChatContextCode_example"; // String | 
try {
    GUserChatInfo result = apiInstance.suggestChatDescription(userChatContextCode);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling GeboUserChatsControllerApi#suggestChatDescription");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **userChatContextCode** | **String**|  |

### Return type

[**GUserChatInfo**](GUserChatInfo.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

