# Oauth2ConfigurationInfo

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**registrationId** | **String** |  | 
**provider** | [**ProviderEnum**](#ProviderEnum) |  |  [optional]
**description** | **String** |  |  [optional]
**configurationType** | [**ConfigurationTypeEnum**](#ConfigurationTypeEnum) |  |  [optional]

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

<a name="ConfigurationTypeEnum"></a>
## Enum: ConfigurationTypeEnum
Name | Value
---- | -----
AUTHENTICATION | &quot;AUTHENTICATION&quot;
INTEGRATION | &quot;INTEGRATION&quot;
