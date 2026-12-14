# SoapNode

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**kind** | [**KindEnum**](#KindEnum) |  |  [optional]
**name** | **String** |  |  [optional]
**namespace** | **String** |  |  [optional]
**argument** | **String** |  |  [optional]
**type** | **String** |  |  [optional]
**minOccurs** | **Integer** |  |  [optional]
**maxOccurs** | **Integer** |  |  [optional]
**nillable** | **Boolean** |  |  [optional]
**enumeration** | **List&lt;String&gt;** |  |  [optional]
**description** | **String** |  |  [optional]
**children** | [**List&lt;SoapNode&gt;**](SoapNode.md) |  |  [optional]

<a name="KindEnum"></a>
## Enum: KindEnum
Name | Value
---- | -----
ELEMENT | &quot;ELEMENT&quot;
ATTRIBUTE | &quot;ATTRIBUTE&quot;
TEXT | &quot;TEXT&quot;
