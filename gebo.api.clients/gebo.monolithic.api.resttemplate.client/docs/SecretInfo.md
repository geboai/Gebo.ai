# SecretInfo

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**code** | **String** |  |  [optional]
**description** | **String** |  |  [optional]
**secretType** | [**SecretTypeEnum**](#SecretTypeEnum) |  |  [optional]
**contextCode** | **String** |  |  [optional]
**readOnly** | **Boolean** |  |  [optional]

<a name="SecretTypeEnum"></a>
## Enum: SecretTypeEnum
Name | Value
---- | -----
USERNAME_PASSWORD | &quot;USERNAME_PASSWORD&quot;
TOKEN | &quot;TOKEN&quot;
SSH_KEY | &quot;SSH_KEY&quot;
CUSTOM_SECRET | &quot;CUSTOM_SECRET&quot;
OAUTH2_STANDARD | &quot;OAUTH2_STANDARD&quot;
OAUTH2_GOOGLE | &quot;OAUTH2_GOOGLE&quot;
GOOGLE_CLOUD_JSON_CREDENTIALS | &quot;GOOGLE_CLOUD_JSON_CREDENTIALS&quot;
OAUTH2_AUTHORIZED_CLIENT | &quot;OAUTH2_AUTHORIZED_CLIENT&quot;
AWS_CONNECTION | &quot;AWS_CONNECTION&quot;
X509_CERTIFICATE | &quot;X509_CERTIFICATE&quot;
GITHUB_APP | &quot;GITHUB_APP&quot;
