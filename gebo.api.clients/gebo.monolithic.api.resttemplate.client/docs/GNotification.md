# GNotification

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**id** | **String** |  |  [optional]
**username** | **String** |  |  [optional]
**notificationTypeId** | **String** |  |  [optional]
**source** | **String** |  |  [optional]
**key** | **String** |  |  [optional]
**severity** | [**SeverityEnum**](#SeverityEnum) |  |  [optional]
**summary** | **String** |  |  [optional]
**detail** | **String** |  |  [optional]
**link** | **String** |  |  [optional]
**data** | **Map&lt;String, Object&gt;** |  |  [optional]
**createdAt** | [**Date**](Date.md) |  |  [optional]
**updatedAt** | [**Date**](Date.md) |  |  [optional]
**readAt** | [**Date**](Date.md) |  |  [optional]
**emailedAt** | [**Date**](Date.md) |  |  [optional]
**emailFailure** | **String** |  |  [optional]

<a name="SeverityEnum"></a>
## Enum: SeverityEnum
Name | Value
---- | -----
INFO | &quot;info&quot;
WARN | &quot;warn&quot;
ERROR | &quot;error&quot;
SUCCESS | &quot;success&quot;
