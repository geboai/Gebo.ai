# GeboAiClient.GChatRule

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**id** | **String** |  | [optional] 
**text** | **String** |  | [optional] 
**scope** | **String** |  | [optional] 
**userChatContextCode** | **String** |  | [optional] 
**ownerUsername** | **String** |  | [optional] 
**accessibleToAll** | **Boolean** |  | [optional] 
**accessibleUsers** | **[String]** |  | [optional] 
**accessibleGroups** | **[String]** |  | [optional] 
**aclAliases** | **[Number]** |  | [optional] 
**chatProfileCode** | **String** |  | [optional] 
**pipelineCode** | **String** |  | [optional] 
**enabled** | **Boolean** |  | [optional] 
**sourceUserChatContextCode** | **String** |  | [optional] 
**sourceRequestId** | **String** |  | [optional] 
**createdAt** | **Date** |  | [optional] 
**modifiedAt** | **Date** |  | [optional] 
**modifiedBy** | **String** |  | [optional] 
**changes** | [**[GChatRuleChange]**](GChatRuleChange.md) |  | [optional] 

<a name="ScopeEnum"></a>
## Enum: ScopeEnum

* `SESSION` (value: `"SESSION"`)
* `USER` (value: `"USER"`)
* `SHARED` (value: `"SHARED"`)

