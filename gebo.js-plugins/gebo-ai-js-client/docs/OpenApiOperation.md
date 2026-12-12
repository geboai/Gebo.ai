# GeboAiClient.OpenApiOperation

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**name** | **String** |  | [optional] 
**method** | **String** |  | [optional] 
**path** | **String** |  | [optional] 
**group** | **String** |  | [optional] 
**description** | **String** |  | [optional] 
**ownDescription** | **String** |  | [optional] 
**exported** | **Boolean** |  | [optional] 
**confirmation** | **String** |  | [optional] 
**deprecated** | **Boolean** |  | [optional] 
**notUsableWhy** | **String** |  | [optional] 
**added** | **Boolean** |  | [optional] 
**removed** | **Boolean** |  | [optional] 
**inputSchema** | **String** |  | [optional] 
**_arguments** | [**[OpenApiArgument]**](OpenApiArgument.md) |  | [optional] 
**bodyContentType** | **String** |  | [optional] 
**bodyRequired** | **Boolean** |  | [optional] 
**answerContentTypes** | **[String]** |  | [optional] 
**accessibleGroups** | **[String]** |  | [optional] 
**accessibleUsers** | **[String]** |  | [optional] 
**accessibleToAll** | **Boolean** |  | [optional] 
**aclAliases** | **[Number]** |  | [optional] 
**aclInherited** | **Boolean** |  | [optional] 

<a name="ConfirmationEnum"></a>
## Enum: ConfirmationEnum

* `NOT_NEEDED` (value: `"NOT_NEEDED"`)
* `AGENTS_WAIT` (value: `"AGENTS_WAIT"`)
* `ACTION_REQUEST` (value: `"ACTION_REQUEST"`)

