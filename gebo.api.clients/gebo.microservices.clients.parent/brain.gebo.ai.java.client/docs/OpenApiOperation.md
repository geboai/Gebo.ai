# OpenApiOperation

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**name** | **String** |  |  [optional]
**method** | **String** |  |  [optional]
**path** | **String** |  |  [optional]
**group** | **String** |  |  [optional]
**description** | **String** |  |  [optional]
**ownDescription** | **String** |  |  [optional]
**exported** | **Boolean** |  |  [optional]
**confirmation** | [**ConfirmationEnum**](#ConfirmationEnum) |  |  [optional]
**deprecated** | **Boolean** |  |  [optional]
**notUsableWhy** | **String** |  |  [optional]
**added** | **Boolean** |  |  [optional]
**removed** | **Boolean** |  |  [optional]
**inputSchema** | **String** |  |  [optional]
**arguments** | [**List&lt;OpenApiArgument&gt;**](OpenApiArgument.md) |  |  [optional]
**bodyContentType** | **String** |  |  [optional]
**bodyRequired** | **Boolean** |  |  [optional]
**answerContentTypes** | **List&lt;String&gt;** |  |  [optional]
**accessibleGroups** | **List&lt;String&gt;** |  |  [optional]
**accessibleUsers** | **List&lt;String&gt;** |  |  [optional]
**accessibleToAll** | **Boolean** |  |  [optional]
**aclAliases** | **List&lt;Integer&gt;** |  |  [optional]
**aclInherited** | **Boolean** |  |  [optional]

<a name="ConfirmationEnum"></a>
## Enum: ConfirmationEnum
Name | Value
---- | -----
NOT_NEEDED | &quot;NOT_NEEDED&quot;
AGENTS_WAIT | &quot;AGENTS_WAIT&quot;
ACTION_REQUEST | &quot;ACTION_REQUEST&quot;
