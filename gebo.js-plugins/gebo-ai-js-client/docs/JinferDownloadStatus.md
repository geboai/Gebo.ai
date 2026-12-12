# GeboAiClient.JinferDownloadStatus

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**kind** | **String** |  | [optional] 
**storedKind** | **String** |  | [optional] 
**ref** | **String** |  | [optional] 
**companions** | **{String: String}** |  | [optional] 
**state** | **String** |  | [optional] 
**startedAt** | **Date** |  | [optional] 
**endedAt** | **Date** |  | [optional] 
**expectedBytes** | **Number** |  | [optional] 
**files** | **[String]** |  | [optional] 
**error** | **String** |  | [optional] 
**node** | **String** |  | [optional] 

<a name="KindEnum"></a>
## Enum: KindEnum

* `CHAT` (value: `"CHAT"`)
* `EMBEDDING` (value: `"EMBEDDING"`)
* `RANKER` (value: `"RANKER"`)
* `DECISION` (value: `"DECISION"`)
* `TEXT_TO_SPEECH` (value: `"TEXT_TO_SPEECH"`)
* `TRANSCRIPT` (value: `"TRANSCRIPT"`)


<a name="StoredKindEnum"></a>
## Enum: StoredKindEnum

* `CHAT` (value: `"CHAT"`)
* `EMBEDDING` (value: `"EMBEDDING"`)
* `RANKER` (value: `"RANKER"`)
* `DECISION` (value: `"DECISION"`)
* `TEXT_TO_SPEECH` (value: `"TEXT_TO_SPEECH"`)
* `TRANSCRIPT` (value: `"TRANSCRIPT"`)


<a name="StateEnum"></a>
## Enum: StateEnum

* `RUNNING` (value: `"RUNNING"`)
* `COMPLETED` (value: `"COMPLETED"`)
* `FAILED` (value: `"FAILED"`)

