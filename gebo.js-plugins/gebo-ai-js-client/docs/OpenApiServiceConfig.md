# GeboAiClient.OpenApiServiceConfig

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**code** | **String** |  | [optional] 
**description** | **String** |  | [optional] 
**userModified** | **String** |  | [optional] 
**userCreated** | **String** |  | [optional] 
**dateModified** | **Date** |  | [optional] 
**dateCreated** | **Date** |  | [optional] 
**descriptionSource** | **String** |  | 
**descriptionUrl** | **String** |  | [optional] 
**descriptionContent** | **String** |  | [optional] 
**baseUrl** | **String** |  | [optional] 
**describedAddresses** | **[String]** |  | [optional] 
**describedTitle** | **String** |  | [optional] 
**describedVersion** | **String** |  | [optional] 
**describedAuthentications** | [**[OpenApiDescribedAuthentication]**](OpenApiDescribedAuthentication.md) |  | [optional] 
**authenticationType** | **String** |  | [optional] 
**secretCode** | **String** |  | [optional] 
**apiKeyName** | **String** |  | [optional] 
**apiKeyLocation** | **String** |  | [optional] 
**oauth2TokenUrl** | **String** |  | [optional] 
**oauth2Scopes** | **String** |  | [optional] 
**awsServiceName** | **String** |  | [optional] 
**exportingPrefix** | **String** |  | [optional] 
**requestTimeoutSeconds** | **Number** |  | [optional] 
**operations** | [**[OpenApiOperation]**](OpenApiOperation.md) |  | [optional] 
**accessibleGroups** | **[String]** |  | [optional] 
**accessibleUsers** | **[String]** |  | [optional] 
**accessibleToAll** | **Boolean** |  | [optional] 
**aclAliases** | **[Number]** |  | [optional] 
**aclInherited** | **Boolean** |  | [optional] 

<a name="DescriptionSourceEnum"></a>
## Enum: DescriptionSourceEnum

* `ADDRESS` (value: `"ADDRESS"`)
* `DOCUMENT` (value: `"DOCUMENT"`)


<a name="AuthenticationTypeEnum"></a>
## Enum: AuthenticationTypeEnum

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

