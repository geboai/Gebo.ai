# GeboAiClient.GSystemMessage

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**id** | **String** |  | [optional] 
**source** | **String** |  | 
**key** | **String** |  | 
**severity** | **String** |  | 
**summary** | **String** |  | 
**detail** | **String** |  | [optional] 
**audience** | **String** |  | 
**recipients** | **[String]** |  | [optional] 
**dismissible** | **Boolean** |  | [optional] 
**revision** | **Number** |  | [optional] 
**createdAt** | **Date** |  | [optional] 
**updatedAt** | **Date** |  | [optional] 
**expiresAt** | **Date** |  | [optional] 

<a name="SeverityEnum"></a>
## Enum: SeverityEnum

* `info` (value: `"info"`)
* `warn` (value: `"warn"`)
* `error` (value: `"error"`)
* `success` (value: `"success"`)


<a name="AudienceEnum"></a>
## Enum: AudienceEnum

* `ADMINS` (value: `"ADMINS"`)
* `USERS` (value: `"USERS"`)
* `ALL` (value: `"ALL"`)

