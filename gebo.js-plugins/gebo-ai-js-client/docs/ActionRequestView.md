# GeboAiClient.ActionRequestView

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**operationId** | **String** |  | [optional] 
**status** | **String** |  | [optional] 
**action** | **String** |  | [optional] 
**toolName** | **String** |  | [optional] 
**attributes** | [**[ToolCallAttribute]**](ToolCallAttribute.md) |  | [optional] 
**owner** | **String** |  | [optional] 
**networkCode** | **String** |  | [optional] 
**askedBy** | **String** |  | [optional] 
**awaited** | **Boolean** |  | [optional] 
**conversationCode** | **String** |  | [optional] 
**conversationAccessible** | **Boolean** |  | [optional] 
**decidable** | **Boolean** |  | [optional] 
**requestedAt** | **Date** |  | [optional] 
**decidedBy** | **String** |  | [optional] 
**decidedAt** | **Date** |  | [optional] 
**message** | **String** |  | [optional] 
**result** | **String** |  | [optional] 
**performedAt** | **Date** |  | [optional] 

<a name="StatusEnum"></a>
## Enum: StatusEnum

* `WAITING` (value: `"WAITING"`)
* `PERFORMING` (value: `"PERFORMING"`)
* `PERFORMED` (value: `"PERFORMED"`)
* `FAILED` (value: `"FAILED"`)
* `REFUSED` (value: `"REFUSED"`)

