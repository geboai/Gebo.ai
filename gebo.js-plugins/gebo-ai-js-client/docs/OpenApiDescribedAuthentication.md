# GeboAiClient.OpenApiDescribedAuthentication

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**name** | **String** |  | [optional] 
**description** | **String** |  | [optional] 
**type** | **String** |  | [optional] 
**apiKeyName** | **String** |  | [optional] 
**apiKeyLocation** | **String** |  | [optional] 
**tokenUrl** | **String** |  | [optional] 
**scopes** | **[String]** |  | [optional] 

<a name="TypeEnum"></a>
## Enum: TypeEnum

* `NONE` (value: `"NONE"`)
* `BASIC` (value: `"BASIC"`)
* `BEARER` (value: `"BEARER"`)
* `API_KEY` (value: `"API_KEY"`)
* `oAUTH2CLIENTCREDENTIALS` (value: `"OAUTH2_CLIENT_CREDENTIALS"`)
* `GOOGLE_SERVICE_ACCOUNT` (value: `"GOOGLE_SERVICE_ACCOUNT"`)
* `AWS_SIGNATURE` (value: `"AWS_SIGNATURE"`)


<a name="ApiKeyLocationEnum"></a>
## Enum: ApiKeyLocationEnum

* `HEADER` (value: `"HEADER"`)
* `QUERY` (value: `"QUERY"`)
* `COOKIE` (value: `"COOKIE"`)

