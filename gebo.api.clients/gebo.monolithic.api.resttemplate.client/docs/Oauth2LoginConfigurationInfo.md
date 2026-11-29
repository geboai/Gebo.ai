# Oauth2LoginConfigurationInfo

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**registrationId** | **String** |  | 
**provider** | [**ProviderEnum**](#ProviderEnum) |  | 
**description** | **String** |  |  [optional]
**userMatching** | [**UserMatchingEnum**](#UserMatchingEnum) |  | 
**userCount** | **Long** |  | 

<a name="ProviderEnum"></a>
## Enum: ProviderEnum
Name | Value
---- | -----
LOCAL | &quot;local&quot;
GOOGLE | &quot;google&quot;
MICROSOFT | &quot;microsoft&quot;
MICROSOFT_MULTITENANT | &quot;microsoft_multitenant&quot;
AWS_COGNITO | &quot;aws_cognito&quot;
AWS_IDENTITY_CENTER | &quot;aws_identity_center&quot;
KEYCLOAK | &quot;keycloak&quot;
OAUTH2_GENERIC | &quot;oauth2_generic&quot;
LDAP | &quot;ldap&quot;

<a name="UserMatchingEnum"></a>
## Enum: UserMatchingEnum
Name | Value
---- | -----
EMAIL | &quot;EMAIL&quot;
LOGIN_NAME | &quot;LOGIN_NAME&quot;
