# GeboAiClient.ConditionEventView

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**correlationId** | **String** |  | [optional] 
**sessionCode** | **String** |  | [optional] 
**externalSystem** | **String** |  | [optional] 
**externalSessionKey** | **String** |  | [optional] 
**conditionId** | **String** |  | [optional] 
**conditionType** | **String** |  | [optional] 
**status** | **String** |  | [optional] 
**reason** | **String** |  | [optional] 
**blockCode** | **String** |  | [optional] 
**sourceSystem** | **String** |  | [optional] 
**source** | [**ConditionSource**](ConditionSource.md) |  | [optional] 
**sourceEventId** | **String** |  | [optional] 
**sourceTimestamp** | **Date** |  | [optional] 
**receivedAt** | **Date** |  | [optional] 
**lastReceivedAt** | **Date** |  | [optional] 
**deliveries** | **Number** |  | [optional] 
**acceptedAt** | **Date** |  | [optional] 
**appliedAt** | **Date** |  | [optional] 
**respawnedToBlockCode** | **String** |  | [optional] 

<a name="StatusEnum"></a>
## Enum: StatusEnum

* `PENDING` (value: `"PENDING"`)
* `ACCEPTED` (value: `"ACCEPTED"`)
* `DISPATCHED` (value: `"DISPATCHED"`)
* `APPLIED` (value: `"APPLIED"`)
* `REFUSED` (value: `"REFUSED"`)
* `STALE` (value: `"STALE"`)
* `EXPIRED` (value: `"EXPIRED"`)
* `FAILED` (value: `"FAILED"`)

