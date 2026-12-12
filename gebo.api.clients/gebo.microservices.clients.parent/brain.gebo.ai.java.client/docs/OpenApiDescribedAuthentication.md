# OpenApiDescribedAuthentication

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**name** | **String** |  |  [optional]
**description** | **String** |  |  [optional]
**type** | [**TypeEnum**](#TypeEnum) |  |  [optional]
**apiKeyName** | **String** |  |  [optional]
**apiKeyLocation** | [**ApiKeyLocationEnum**](#ApiKeyLocationEnum) |  |  [optional]
**tokenUrl** | **String** |  |  [optional]
**scopes** | **List&lt;String&gt;** |  |  [optional]

<a name="TypeEnum"></a>
## Enum: TypeEnum
Name | Value
---- | -----
NONE | &quot;NONE&quot;
BASIC | &quot;BASIC&quot;
BEARER | &quot;BEARER&quot;
API_KEY | &quot;API_KEY&quot;
OAUTH2_CLIENT_CREDENTIALS | &quot;OAUTH2_CLIENT_CREDENTIALS&quot;
GOOGLE_SERVICE_ACCOUNT | &quot;GOOGLE_SERVICE_ACCOUNT&quot;
AWS_SIGNATURE | &quot;AWS_SIGNATURE&quot;

<a name="ApiKeyLocationEnum"></a>
## Enum: ApiKeyLocationEnum
Name | Value
---- | -----
HEADER | &quot;HEADER&quot;
QUERY | &quot;QUERY&quot;
COOKIE | &quot;COOKIE&quot;
