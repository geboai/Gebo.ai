# GeboAiClient.NotificationsAdminControllerApi

All URIs are relative to *http://localhost:12999*

Method | HTTP request | Description
------------- | ------------- | -------------
[**getNotificationsDefault**](NotificationsAdminControllerApi.md#getNotificationsDefault) | **GET** /api/admin/NotificationsAdminController/getNotificationsDefault | 
[**resetNotificationsDefault**](NotificationsAdminControllerApi.md#resetNotificationsDefault) | **POST** /api/admin/NotificationsAdminController/resetNotificationsDefault | 
[**setNotificationsDefault**](NotificationsAdminControllerApi.md#setNotificationsDefault) | **POST** /api/admin/NotificationsAdminController/setNotificationsDefault | 

<a name="getNotificationsDefault"></a>
# **getNotificationsDefault**
> NotificationsDefaultView getNotificationsDefault()



### Example
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.NotificationsAdminControllerApi();
apiInstance.getNotificationsDefault().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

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
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.NotificationsAdminControllerApi();
apiInstance.resetNotificationsDefault().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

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
```javascript
import {GeboAiClient} from 'gebo.ai.client.js';

let apiInstance = new GeboAiClient.NotificationsAdminControllerApi();
let body = new GeboAiClient.NotificationsDefaultChoice(); // NotificationsDefaultChoice | 

apiInstance.setNotificationsDefault(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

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

