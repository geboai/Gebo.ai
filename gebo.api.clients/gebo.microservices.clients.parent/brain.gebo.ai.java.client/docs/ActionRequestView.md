# ActionRequestView

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**operationId** | **String** |  |  [optional]
**status** | [**StatusEnum**](#StatusEnum) |  |  [optional]
**action** | **String** |  |  [optional]
**toolName** | **String** |  |  [optional]
**attributes** | [**List&lt;ToolCallAttribute&gt;**](ToolCallAttribute.md) |  |  [optional]
**owner** | **String** |  |  [optional]
**networkCode** | **String** |  |  [optional]
**askedBy** | **String** |  |  [optional]
**awaited** | **Boolean** |  |  [optional]
**conversationCode** | **String** |  |  [optional]
**conversationAccessible** | **Boolean** |  |  [optional]
**decidable** | **Boolean** |  |  [optional]
**requestedAt** | [**Date**](Date.md) |  |  [optional]
**decidedBy** | **String** |  |  [optional]
**decidedAt** | [**Date**](Date.md) |  |  [optional]
**message** | **String** |  |  [optional]
**result** | **String** |  |  [optional]
**performedAt** | [**Date**](Date.md) |  |  [optional]

<a name="StatusEnum"></a>
## Enum: StatusEnum
Name | Value
---- | -----
WAITING | &quot;WAITING&quot;
PERFORMING | &quot;PERFORMING&quot;
PERFORMED | &quot;PERFORMED&quot;
FAILED | &quot;FAILED&quot;
REFUSED | &quot;REFUSED&quot;
