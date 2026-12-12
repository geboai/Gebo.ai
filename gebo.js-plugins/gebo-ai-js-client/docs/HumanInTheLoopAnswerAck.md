# GeboAiClient.HumanInTheLoopAnswerAck

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**blockCode** | **String** |  | [optional] 
**outcome** | **String** |  | [optional] 
**reason** | **String** |  | [optional] 
**answers** | [**[ConditionEventAck]**](ConditionEventAck.md) |  | [optional] 
**stillWaitingFor** | **[String]** |  | [optional] 
**otherConditionsWaiting** | **Number** |  | [optional] 

<a name="OutcomeEnum"></a>
## Enum: OutcomeEnum

* `ANSWERED` (value: `"ANSWERED"`)
* `NOT_FOUND` (value: `"NOT_FOUND"`)
* `REFUSED` (value: `"REFUSED"`)

