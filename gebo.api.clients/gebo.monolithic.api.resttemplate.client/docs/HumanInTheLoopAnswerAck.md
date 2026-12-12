# HumanInTheLoopAnswerAck

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**blockCode** | **String** |  |  [optional]
**outcome** | [**OutcomeEnum**](#OutcomeEnum) |  |  [optional]
**reason** | **String** |  |  [optional]
**answers** | [**List&lt;ConditionEventAck&gt;**](ConditionEventAck.md) |  |  [optional]
**stillWaitingFor** | **List&lt;String&gt;** |  |  [optional]
**otherConditionsWaiting** | **Integer** |  |  [optional]

<a name="OutcomeEnum"></a>
## Enum: OutcomeEnum
Name | Value
---- | -----
ANSWERED | &quot;ANSWERED&quot;
NOT_FOUND | &quot;NOT_FOUND&quot;
REFUSED | &quot;REFUSED&quot;
