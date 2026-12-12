# BrainClient.GeboTextToSpeechControllerApi

All URIs are relative to *http://localhost:13001/brain*

Method | HTTP request | Description
------------- | ------------- | -------------
[**isEnabledTextToSpeech**](GeboTextToSpeechControllerApi.md#isEnabledTextToSpeech) | **GET** /api/users/GeboTextToSpeechController/isEnabled | 
[**speechText**](GeboTextToSpeechControllerApi.md#speechText) | **POST** /api/users/GeboTextToSpeechController/speechText | 

<a name="isEnabledTextToSpeech"></a>
# **isEnabledTextToSpeech**
> &#x27;Boolean&#x27; isEnabledTextToSpeech()



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboTextToSpeechControllerApi();
apiInstance.isEnabledTextToSpeech().then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters
This endpoint does not need any parameter.

### Return type

**&#x27;Boolean&#x27;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json

<a name="speechText"></a>
# **speechText**
> &#x27;Blob&#x27; speechText(body)



### Example
```javascript
import {BrainClient} from 'gebo.brain.client.js';

let apiInstance = new BrainClient.GeboTextToSpeechControllerApi();
let body = new BrainClient.SpeechRequest(); // SpeechRequest | 

apiInstance.speechText(body).then((data) => {
  console.log('API called successfully. Returned data: ' + data);
}, (error) => {
  console.error(error);
});

```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**SpeechRequest**](SpeechRequest.md)|  | 

### Return type

**&#x27;Blob&#x27;**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/octet-stream

