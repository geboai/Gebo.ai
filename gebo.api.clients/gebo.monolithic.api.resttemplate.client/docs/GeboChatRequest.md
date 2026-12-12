# GeboChatRequest

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**id** | **String** |  |  [optional]
**userChatContextCode** | **String** |  |  [optional]
**chatProfileCode** | **String** |  |  [optional]
**chatModelCode** | **String** |  |  [optional]
**streamResponse** | **Boolean** |  |  [optional]
**query** | **String** |  |  [optional]
**rewrittenQuery** | **String** |  |  [optional]
**customRagConfig** | [**GeboRagRequestCustomConfig**](GeboRagRequestCustomConfig.md) |  |  [optional]
**choosedKnowledgeBases** | **List&lt;String&gt;** |  |  [optional]
**chatPipelineProcessId** | **String** |  |  [optional]
**forcedRequestDocuments** | **List&lt;String&gt;** |  |  [optional]
**forcedDocumentsRef** | [**List&lt;GResponseDocumentRef&gt;**](GResponseDocumentRef.md) |  |  [optional]
**userUploadedContents** | [**List&lt;UserUploadedContent&gt;**](UserUploadedContent.md) |  |  [optional]
**deepSearchDataSources** | **List&lt;String&gt;** |  |  [optional]
**userIntent** | [**UserIntentEnum**](#UserIntentEnum) |  |  [optional]
**searchRequested** | **Boolean** |  |  [optional]
**searchForbidden** | **Boolean** |  |  [optional]
**userLanguage** | **String** |  |  [optional]
**runOrigin** | **String** |  |  [optional]
**attended** | **Boolean** |  |  [optional]
**requestContextType** | [**RequestContextTypeEnum**](#RequestContextTypeEnum) |  |  [optional]
**externalSystem** | **String** |  |  [optional]
**externalSessionKey** | **String** |  |  [optional]
**networkOfAgentsSuspendedStateReaction** | [**NetworkOfAgentsSuspendedStateReaction**](NetworkOfAgentsSuspendedStateReaction.md) |  |  [optional]
**additionalContents** | [**List&lt;AdditionalContent&gt;**](AdditionalContent.md) |  |  [optional]
**tokensSize** | **Integer** |  |  [optional]

<a name="UserIntentEnum"></a>
## Enum: UserIntentEnum
Name | Value
---- | -----
QA | &quot;QA&quot;
HOWTO | &quot;HOWTO&quot;
DECISION | &quot;DECISION&quot;
SUMMARY | &quot;SUMMARY&quot;
ANALISYS | &quot;ANALISYS&quot;
IMAGE_GENERATION | &quot;IMAGE_GENERATION&quot;
UNKNOWN | &quot;UNKNOWN&quot;

<a name="RequestContextTypeEnum"></a>
## Enum: RequestContextTypeEnum
Name | Value
---- | -----
CHAT | &quot;CHAT&quot;
NON_INTERACTIVE_SERVICE | &quot;NON_INTERACTIVE_SERVICE&quot;
