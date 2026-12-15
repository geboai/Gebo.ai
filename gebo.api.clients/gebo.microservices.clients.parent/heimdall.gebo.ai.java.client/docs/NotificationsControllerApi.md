# NotificationsControllerApi

All URIs are relative to *http://localhost:13018/heimdall*

Method | HTTP request | Description
------------- | ------------- | -------------
[**getMyNotificationPreference**](NotificationsControllerApi.md#getMyNotificationPreference) | **GET** /api/users/NotificationsController/getMyNotificationPreference | 
[**getMyNotifications**](NotificationsControllerApi.md#getMyNotifications) | **GET** /api/users/NotificationsController/getMyNotifications | 
[**getMyUnreadNotificationsCount**](NotificationsControllerApi.md#getMyUnreadNotificationsCount) | **GET** /api/users/NotificationsController/getMyUnreadNotificationsCount | 
[**markAllMyNotificationsRead**](NotificationsControllerApi.md#markAllMyNotificationsRead) | **POST** /api/users/NotificationsController/markAllMyNotificationsRead | 
[**markMyNotificationsRead**](NotificationsControllerApi.md#markMyNotificationsRead) | **POST** /api/users/NotificationsController/markMyNotificationsRead | 
[**setMyNotificationPreference**](NotificationsControllerApi.md#setMyNotificationPreference) | **POST** /api/users/NotificationsController/setMyNotificationPreference | 

<a name="getMyNotificationPreference"></a>
# **getMyNotificationPreference**
> NotificationPreferenceView getMyNotificationPreference()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.heimdall.invoker.ApiException;
//import gebo.microservices.api.client.heimdall.api.NotificationsControllerApi;


NotificationsControllerApi apiInstance = new NotificationsControllerApi();
try {
    NotificationPreferenceView result = apiInstance.getMyNotificationPreference();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling NotificationsControllerApi#getMyNotificationPreference");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**NotificationPreferenceView**](NotificationPreferenceView.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getMyNotifications"></a>
# **getMyNotifications**
> List&lt;GNotification&gt; getMyNotifications()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.heimdall.invoker.ApiException;
//import gebo.microservices.api.client.heimdall.api.NotificationsControllerApi;


NotificationsControllerApi apiInstance = new NotificationsControllerApi();
try {
    List<GNotification> result = apiInstance.getMyNotifications();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling NotificationsControllerApi#getMyNotifications");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

[**List&lt;GNotification&gt;**](GNotification.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getMyUnreadNotificationsCount"></a>
# **getMyUnreadNotificationsCount**
> Long getMyUnreadNotificationsCount()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.heimdall.invoker.ApiException;
//import gebo.microservices.api.client.heimdall.api.NotificationsControllerApi;


NotificationsControllerApi apiInstance = new NotificationsControllerApi();
try {
    Long result = apiInstance.getMyUnreadNotificationsCount();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling NotificationsControllerApi#getMyUnreadNotificationsCount");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

**Long**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="markAllMyNotificationsRead"></a>
# **markAllMyNotificationsRead**
> Integer markAllMyNotificationsRead()



### Example
```java
// Import classes:
//import gebo.microservices.api.client.heimdall.invoker.ApiException;
//import gebo.microservices.api.client.heimdall.api.NotificationsControllerApi;


NotificationsControllerApi apiInstance = new NotificationsControllerApi();
try {
    Integer result = apiInstance.markAllMyNotificationsRead();
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling NotificationsControllerApi#markAllMyNotificationsRead");
    e.printStackTrace();
}
```

### Parameters
This endpoint does not need any parameter.

### Return type

**Integer**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="markMyNotificationsRead"></a>
# **markMyNotificationsRead**
> Integer markMyNotificationsRead(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.heimdall.invoker.ApiException;
//import gebo.microservices.api.client.heimdall.api.NotificationsControllerApi;


NotificationsControllerApi apiInstance = new NotificationsControllerApi();
NotificationsToMark body = new NotificationsToMark(); // NotificationsToMark | 
try {
    Integer result = apiInstance.markMyNotificationsRead(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling NotificationsControllerApi#markMyNotificationsRead");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**NotificationsToMark**](NotificationsToMark.md)|  |

### Return type

**Integer**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="setMyNotificationPreference"></a>
# **setMyNotificationPreference**
> NotificationPreferenceView setMyNotificationPreference(body)



### Example
```java
// Import classes:
//import gebo.microservices.api.client.heimdall.invoker.ApiException;
//import gebo.microservices.api.client.heimdall.api.NotificationsControllerApi;


NotificationsControllerApi apiInstance = new NotificationsControllerApi();
NotificationPreferenceChoice body = new NotificationPreferenceChoice(); // NotificationPreferenceChoice | 
try {
    NotificationPreferenceView result = apiInstance.setMyNotificationPreference(body);
    System.out.println(result);
} catch (ApiException e) {
    System.err.println("Exception when calling NotificationsControllerApi#setMyNotificationPreference");
    e.printStackTrace();
}
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**NotificationPreferenceChoice**](NotificationPreferenceChoice.md)|  |

### Return type

[**NotificationPreferenceView**](NotificationPreferenceView.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

