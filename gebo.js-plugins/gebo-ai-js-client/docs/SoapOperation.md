# GeboAiClient.SoapOperation

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**name** | **String** |  | [optional] 
**operationName** | **String** |  | [optional] 
**soapAction** | **String** |  | [optional] 
**addressingAction** | **String** |  | [optional] 
**style** | **String** |  | [optional] 
**rpcNamespace** | **String** |  | [optional] 
**description** | **String** |  | [optional] 
**ownDescription** | **String** |  | [optional] 
**exported** | **Boolean** |  | [optional] 
**confirmation** | **String** |  | [optional] 
**notUsableWhy** | **String** |  | [optional] 
**added** | **Boolean** |  | [optional] 
**removed** | **Boolean** |  | [optional] 
**inputSchema** | **String** |  | [optional] 
**inputParts** | [**[SoapPart]**](SoapPart.md) |  | [optional] 
**accessibleGroups** | **[String]** |  | [optional] 
**accessibleUsers** | **[String]** |  | [optional] 
**accessibleToAll** | **Boolean** |  | [optional] 
**aclAliases** | **[Number]** |  | [optional] 
**aclInherited** | **Boolean** |  | [optional] 

<a name="StyleEnum"></a>
## Enum: StyleEnum

* `DOCUMENT` (value: `"DOCUMENT"`)
* `RPC` (value: `"RPC"`)


<a name="ConfirmationEnum"></a>
## Enum: ConfirmationEnum

* `NOT_NEEDED` (value: `"NOT_NEEDED"`)
* `AGENTS_WAIT` (value: `"AGENTS_WAIT"`)
* `ACTION_REQUEST` (value: `"ACTION_REQUEST"`)

