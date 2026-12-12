# OpenApiArgument

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**name** | **String** |  |  [optional]
**wireName** | **String** |  |  [optional]
**place** | [**PlaceEnum**](#PlaceEnum) |  |  [optional]
**required** | **Boolean** |  |  [optional]
**style** | **String** |  |  [optional]
**explode** | **Boolean** |  |  [optional]
**allowReserved** | **Boolean** |  |  [optional]
**contentType** | **String** |  |  [optional]
**file** | **Boolean** |  |  [optional]

<a name="PlaceEnum"></a>
## Enum: PlaceEnum
Name | Value
---- | -----
PATH | &quot;PATH&quot;
QUERY | &quot;QUERY&quot;
HEADER | &quot;HEADER&quot;
COOKIE | &quot;COOKIE&quot;
BODY_PROPERTY | &quot;BODY_PROPERTY&quot;
BODY | &quot;BODY&quot;
