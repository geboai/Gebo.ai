# NotificationsAdminControllerApi

All URIs are relative to *http://localhost:13018/heimdall*

Method | HTTP request | Description
------------- | ------------- | -------------
[**getNotificationsDefault**](NotificationsAdminControllerApi.md#getNotificationsDefault) | **GET** /api/admin/NotificationsAdminController/getNotificationsDefault | 
[**resetNotificationsDefault**](NotificationsAdminControllerApi.md#resetNotificationsDefault) | **POST** /api/admin/NotificationsAdminController/resetNotificationsDefault | 
[**setNotificationsDefault**](NotificationsAdminControllerApi.md#setNotificationsDefault) | **POST** /api/admin/NotificationsAdminController/setNotificationsDefault | 

<a name="getNotificationsDefault"></a>
# **getNotificationsDefault**
> NotificationsDefaultView getNotificationsDefault()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.heimdall.invoker.ApiException;
//import gebo.microservices.api.client.heimdall.api.NotificationsAdminControllerApi;


NotificationsAdminControllerApi apiInstance = new NotificationsAdminControllerApi();
try {
    NotificationsDefaultView result = apiInstance.getNotificationsDefault();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling NotificationsAdminControllerApi#getNotificationsDefault");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**NotificationsDefaultView**](NotificationsDefaultView.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="resetNotificationsDefault"></a>
# **resetNotificationsDefault**
> NotificationsDefaultView resetNotificationsDefault()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.heimdall.invoker.ApiException;
//import gebo.microservices.api.client.heimdall.api.NotificationsAdminControllerApi;


NotificationsAdminControllerApi apiInstance = new NotificationsAdminControllerApi();
try {
    NotificationsDefaultView result = apiInstance.resetNotificationsDefault();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling NotificationsAdminControllerApi#resetNotificationsDefault");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**NotificationsDefaultView**](NotificationsDefaultView.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="setNotificationsDefault"></a>
# **setNotificationsDefault**
> NotificationsDefaultView setNotificationsDefault(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.heimdall.invoker.ApiException;
//import gebo.microservices.api.client.heimdall.api.NotificationsAdminControllerApi;


NotificationsAdminControllerApi apiInstance = new NotificationsAdminControllerApi();
NotificationsDefaultChoice body = new NotificationsDefaultChoice(); // NotificationsDefaultChoice | 
try {
    NotificationsDefaultView result = apiInstance.setNotificationsDefault(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling NotificationsAdminControllerApi#setNotificationsDefault");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**NotificationsDefaultChoice**](NotificationsDefaultChoice.md)|  |

### Return type

[**NotificationsDefaultView**](NotificationsDefaultView.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

