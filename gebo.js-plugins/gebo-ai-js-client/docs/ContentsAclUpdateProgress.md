# GeboAiClient.ContentsAclUpdateProgress

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**jobId** | **String** |  | [optional] 
**state** | **String** |  | [optional] 
**total** | **Number** |  | [optional] 
**done** | **Number** |  | [optional] 
**failed** | **Number** |  | [optional] 
**kept** | **Number** |  | [optional] 
**restored** | **Number** |  | [optional] 
**dataSources** | **Number** |  | [optional] 
**dataSourcesDone** | **Number** |  | [optional] 
**dataSourcesBeingIngested** | **[String]** |  | [optional] 
**errorMessage** | **String** |  | [optional] 
**lastMessage** | **Boolean** |  | [optional] 

<a name="StateEnum"></a>
## Enum: StateEnum

* `RUNNING` (value: `"RUNNING"`)
* `STOPPING` (value: `"STOPPING"`)
* `RESTORING` (value: `"RESTORING"`)
* `COMPLETED` (value: `"COMPLETED"`)
* `STOPPED` (value: `"STOPPED"`)
* `RESTORED` (value: `"RESTORED"`)
* `FAILED` (value: `"FAILED"`)

