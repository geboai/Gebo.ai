# SoapOperation

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**name** | **String** |  |  [optional]
**operationName** | **String** |  |  [optional]
**soapAction** | **String** |  |  [optional]
**addressingAction** | **String** |  |  [optional]
**style** | [**StyleEnum**](#StyleEnum) |  |  [optional]
**rpcNamespace** | **String** |  |  [optional]
**description** | **String** |  |  [optional]
**ownDescription** | **String** |  |  [optional]
**exported** | **Boolean** |  |  [optional]
**confirmation** | [**ConfirmationEnum**](#ConfirmationEnum) |  |  [optional]
**notUsableWhy** | **String** |  |  [optional]
**added** | **Boolean** |  |  [optional]
**removed** | **Boolean** |  |  [optional]
**inputSchema** | **String** |  |  [optional]
**inputParts** | [**List&lt;SoapPart&gt;**](SoapPart.md) |  |  [optional]
**accessibleGroups** | **List&lt;String&gt;** |  |  [optional]
**accessibleUsers** | **List&lt;String&gt;** |  |  [optional]
**accessibleToAll** | **Boolean** |  |  [optional]
**aclAliases** | **List&lt;Integer&gt;** |  |  [optional]
**aclInherited** | **Boolean** |  |  [optional]

<a name="StyleEnum"></a>
## Enum: StyleEnum
Name | Value
---- | -----
DOCUMENT | &quot;DOCUMENT&quot;
RPC | &quot;RPC&quot;

<a name="ConfirmationEnum"></a>
## Enum: ConfirmationEnum
Name | Value
---- | -----
NOT_NEEDED | &quot;NOT_NEEDED&quot;
AGENTS_WAIT | &quot;AGENTS_WAIT&quot;
ACTION_REQUEST | &quot;ACTION_REQUEST&quot;
