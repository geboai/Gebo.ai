# GeboAiClient.GeboChatRequest

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**id** | **String** |  | [optional] 
**userChatContextCode** | **String** |  | [optional] 
**chatProfileCode** | **String** |  | [optional] 
**chatModelCode** | **String** |  | [optional] 
**streamResponse** | **Boolean** |  | [optional] 
**query** | **String** |  | [optional] 
**rewrittenQuery** | **String** |  | [optional] 
**customRagConfig** | [**GeboRagRequestCustomConfig**](GeboRagRequestCustomConfig.md) |  | [optional] 
**choosedKnowledgeBases** | **[String]** |  | [optional] 
**chatPipelineProcessId** | **String** |  | [optional] 
**forcedRequestDocuments** | **[String]** |  | [optional] 
**forcedDocumentsRef** | [**[GResponseDocumentRef]**](GResponseDocumentRef.md) |  | [optional] 
**userUploadedContents** | [**[UserUploadedContent]**](UserUploadedContent.md) |  | [optional] 
**deepSearchDataSources** | **[String]** |  | [optional] 
**userIntent** | **String** |  | [optional] 
**searchRequested** | **Boolean** |  | [optional] 
**searchForbidden** | **Boolean** |  | [optional] 
**userLanguage** | **String** |  | [optional] 
**runOrigin** | **String** |  | [optional] 
**attended** | **Boolean** |  | [optional] 
**requestContextType** | **String** |  | [optional] 
**externalSystem** | **String** |  | [optional] 
**externalSessionKey** | **String** |  | [optional] 
**networkOfAgentsSuspendedStateReaction** | [**NetworkOfAgentsSuspendedStateReaction**](NetworkOfAgentsSuspendedStateReaction.md) |  | [optional] 
**additionalContents** | [**[AdditionalContent]**](AdditionalContent.md) |  | [optional] 
**tokensSize** | **Number** |  | [optional] 

<a name="UserIntentEnum"></a>
## Enum: UserIntentEnum

* `QA` (value: `"QA"`)
* `HOWTO` (value: `"HOWTO"`)
* `DECISION` (value: `"DECISION"`)
* `SUMMARY` (value: `"SUMMARY"`)
* `ANALISYS` (value: `"ANALISYS"`)
* `IMAGE_GENERATION` (value: `"IMAGE_GENERATION"`)
* `UNKNOWN` (value: `"UNKNOWN"`)


<a name="RequestContextTypeEnum"></a>
## Enum: RequestContextTypeEnum

* `CHAT` (value: `"CHAT"`)
* `NON_INTERACTIVE_SERVICE` (value: `"NON_INTERACTIVE_SERVICE"`)

