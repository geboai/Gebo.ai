# SoapServiceConfig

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
**describedTitle** | **String** |  |  [optional]
**describedNamespace** | **String** |  |  [optional]
**describedPorts** | [**List&lt;SoapDescribedPort&gt;**](SoapDescribedPort.md) |  |  [optional]
**serviceName** | **String** |  |  [optional]
**portName** | **String** |  |  [optional]
**soapVersion** | [**SoapVersionEnum**](#SoapVersionEnum) |  |  [optional]
**endpointUrl** | **String** |  |  [optional]
**authenticationType** | [**AuthenticationTypeEnum**](#AuthenticationTypeEnum) |  |  [optional]
**secretCode** | **String** |  |  [optional]
**apiKeyName** | **String** |  |  [optional]
**apiKeyLocation** | [**ApiKeyLocationEnum**](#ApiKeyLocationEnum) |  |  [optional]
**oauth2TokenUrl** | **String** |  |  [optional]
**oauth2Scopes** | **String** |  |  [optional]
**awsServiceName** | **String** |  |  [optional]
**clientCertificateSecretCode** | **String** |  |  [optional]
**wssUsernameToken** | **Boolean** |  |  [optional]
**wssUsernameSecretCode** | **String** |  |  [optional]
**wssPasswordType** | [**WssPasswordTypeEnum**](#WssPasswordTypeEnum) |  |  [optional]
**wssSignature** | **Boolean** |  |  [optional]
**wssSignatureSecretCode** | **String** |  |  [optional]
**wssSignatureAlgorithm** | [**WssSignatureAlgorithmEnum**](#WssSignatureAlgorithmEnum) |  |  [optional]
**wssKeyReference** | [**WssKeyReferenceEnum**](#WssKeyReferenceEnum) |  |  [optional]
**wssTimestamp** | **Boolean** |  |  [optional]
**wssTimestampTtlSeconds** | **Integer** |  |  [optional]
**wsAddressing** | **Boolean** |  |  [optional]
**exportingPrefix** | **String** |  |  [optional]
**requestTimeoutSeconds** | **Integer** |  |  [optional]
**operations** | [**List&lt;SoapOperation&gt;**](SoapOperation.md) |  |  [optional]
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

<a name="SoapVersionEnum"></a>
## Enum: SoapVersionEnum
Name | Value
---- | -----
_11 | &quot;SOAP_11&quot;
_12 | &quot;SOAP_12&quot;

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

<a name="WssPasswordTypeEnum"></a>
## Enum: WssPasswordTypeEnum
Name | Value
---- | -----
TEXT | &quot;TEXT&quot;
DIGEST | &quot;DIGEST&quot;

<a name="WssSignatureAlgorithmEnum"></a>
## Enum: WssSignatureAlgorithmEnum
Name | Value
---- | -----
RSA_SHA256 | &quot;RSA_SHA256&quot;
RSA_SHA1 | &quot;RSA_SHA1&quot;
ECDSA_SHA256 | &quot;ECDSA_SHA256&quot;

<a name="WssKeyReferenceEnum"></a>
## Enum: WssKeyReferenceEnum
Name | Value
---- | -----
BINARY_SECURITY_TOKEN | &quot;BINARY_SECURITY_TOKEN&quot;
ISSUER_SERIAL | &quot;ISSUER_SERIAL&quot;
