# GeboAiClient.NotificationsControllerApi

All URIs are relative to *http://localhost:12999*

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
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.NotificationsControllerApi();
apiInstance.getMyNotificationPreference().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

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
> [GNotification] getMyNotifications()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.NotificationsControllerApi();
apiInstance.getMyNotifications().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

[**[GNotification]**](GNotification.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="getMyUnreadNotificationsCount"></a>
# **getMyUnreadNotificationsCount**
> &#x27;Number&#x27; getMyUnreadNotificationsCount()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.NotificationsControllerApi();
apiInstance.getMyUnreadNotificationsCount().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

**&#x27;Number&#x27;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="markAllMyNotificationsRead"></a>
# **markAllMyNotificationsRead**
> &#x27;Number&#x27; markAllMyNotificationsRead()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.NotificationsControllerApi();
apiInstance.markAllMyNotificationsRead().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

**&#x27;Number&#x27;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="markMyNotificationsRead"></a>
# **markMyNotificationsRead**
> &#x27;Number&#x27; markMyNotificationsRead(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.NotificationsControllerApi();
let body = new GeboAiClient.NotificationsToMark(); // NotificationsToMark | 

apiInstance.markMyNotificationsRead(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**NotificationsToMark**](NotificationsToMark.md)|  | 

### Return type

**&#x27;Number&#x27;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json

<a name="setMyNotificationPreference"></a>
# **setMyNotificationPreference**
> NotificationPreferenceView setMyNotificationPreference(body)



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.NotificationsControllerApi();
let body = new GeboAiClient.NotificationPreferenceChoice(); // NotificationPreferenceChoice | 

apiInstance.setMyNotificationPreference(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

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

