# OpenApiServiceConfig

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**code** | **String** |  |  [optional]
**description** | **String** |  |  [optional]
**userModified** | **String** |  |  [optional]
**userCreated** | **String** |  |  [optional]
**dateModified** | [**Date**](Date.md) |  |  [optional]
**dateCreated** | [**Date**](Date.md) |  |  [optional]
**descriptionSource** | [**DescriptionSourceEnum**](#DescriptionSourceEnum) |  | 
**descriptionUrl** | **String** |  |  [optional]
**descriptionContent** | **String** |  |  [optional]
**baseUrl** | **String** |  |  [optional]
**describedAddresses** | **List&lt;String&gt;** |  |  [optional]
**describedTitle** | **String** |  |  [optional]
**describedVersion** | **String** |  |  [optional]
**describedAuthentications** | [**List&lt;OpenApiDescribedAuthentication&gt;**](OpenApiDescribedAuthentication.md) |  |  [optional]
**authenticationType** | [**AuthenticationTypeEnum**](#AuthenticationTypeEnum) |  |  [optional]
**secretCode** | **String** |  |  [optional]
**apiKeyName** | **String** |  |  [optional]
**apiKeyLocation** | [**ApiKeyLocationEnum**](#ApiKeyLocationEnum) |  |  [optional]
**oauth2TokenUrl** | **String** |  |  [optional]
**oauth2Scopes** | **String** |  |  [optional]
**awsServiceName** | **String** |  |  [optional]
**exportingPrefix** | **String** |  |  [optional]
**requestTimeoutSeconds** | **Integer** |  |  [optional]
**operations** | [**List&lt;OpenApiOperation&gt;**](OpenApiOperation.md) |  |  [optional]
**accessibleGroups** | **List&lt;String&gt;** |  |  [optional]
**accessibleUsers** | **List&lt;String&gt;** |  |  [optional]
**accessibleToAll** | **Boolean** |  |  [optional]
**aclAliases** | **List&lt;Integer&gt;** |  |  [optional]
**aclInherited** | **Boolean** |  |  [optional]

<a name="DescriptionSourceEnum"></a>
## Enum: DescriptionSourceEnum
Name | Value
---- | -----
ADDRESS | &quot;ADDRESS&quot;
DOCUMENT | &quot;DOCUMENT&quot;

<a name="AuthenticationTypeEnum"></a>
## Enum: AuthenticationTypeEnum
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
