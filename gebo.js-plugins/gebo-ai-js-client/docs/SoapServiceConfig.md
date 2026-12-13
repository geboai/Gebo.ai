# GeboAiClient.SoapServiceConfig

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
**describedTitle** | **String** |  | [optional] 
**describedNamespace** | **String** |  | [optional] 
**describedPorts** | [**[SoapDescribedPort]**](SoapDescribedPort.md) |  | [optional] 
**serviceName** | **String** |  | [optional] 
**portName** | **String** |  | [optional] 
**soapVersion** | **String** |  | [optional] 
**endpointUrl** | **String** |  | [optional] 
**authenticationType** | **String** |  | [optional] 
**secretCode** | **String** |  | [optional] 
**apiKeyName** | **String** |  | [optional] 
**apiKeyLocation** | **String** |  | [optional] 
**oauth2TokenUrl** | **String** |  | [optional] 
**oauth2Scopes** | **String** |  | [optional] 
**awsServiceName** | **String** |  | [optional] 
**clientCertificateSecretCode** | **String** |  | [optional] 
**wssUsernameToken** | **Boolean** |  | [optional] 
**wssUsernameSecretCode** | **String** |  | [optional] 
**wssPasswordType** | **String** |  | [optional] 
**wssSignature** | **Boolean** |  | [optional] 
**wssSignatureSecretCode** | **String** |  | [optional] 
**wssSignatureAlgorithm** | **String** |  | [optional] 
**wssKeyReference** | **String** |  | [optional] 
**wssTimestamp** | **Boolean** |  | [optional] 
**wssTimestampTtlSeconds** | **Number** |  | [optional] 
**wsAddressing** | **Boolean** |  | [optional] 
**exportingPrefix** | **String** |  | [optional] 
**requestTimeoutSeconds** | **Number** |  | [optional] 
**operations** | [**[SoapOperation]**](SoapOperation.md) |  | [optional] 
**accessibleGroups** | **[String]** |  | [optional] 
**accessibleUsers** | **[String]** |  | [optional] 
**accessibleToAll** | **Boolean** |  | [optional] 
**aclAliases** | **[Number]** |  | [optional] 
**aclInherited** | **Boolean** |  | [optional] 

<a name="DescriptionSourceEnum"></a>
## Enum: DescriptionSourceEnum

* `ADDRESS` (value: `"ADDRESS"`)
* `DOCUMENT` (value: `"DOCUMENT"`)


<a name="SoapVersionEnum"></a>
## Enum: SoapVersionEnum

* `_11` (value: `"SOAP_11"`)
* `_12` (value: `"SOAP_12"`)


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


<a name="WssPasswordTypeEnum"></a>
## Enum: WssPasswordTypeEnum

* `TEXT` (value: `"TEXT"`)
* `DIGEST` (value: `"DIGEST"`)


<a name="WssSignatureAlgorithmEnum"></a>
## Enum: WssSignatureAlgorithmEnum

* `rSASHA256` (value: `"RSA_SHA256"`)
* `rSASHA1` (value: `"RSA_SHA1"`)
* `eCDSASHA256` (value: `"ECDSA_SHA256"`)


<a name="WssKeyReferenceEnum"></a>
## Enum: WssKeyReferenceEnum

* `BINARY_SECURITY_TOKEN` (value: `"BINARY_SECURITY_TOKEN"`)
* `ISSUER_SERIAL` (value: `"ISSUER_SERIAL"`)

