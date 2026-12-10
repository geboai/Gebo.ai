# JinferDownloadStatus

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**kind** | [**KindEnum**](#KindEnum) |  |  [optional]
**storedKind** | [**StoredKindEnum**](#StoredKindEnum) |  |  [optional]
**ref** | **String** |  |  [optional]
**companions** | **Map&lt;String, String&gt;** |  |  [optional]
**state** | [**StateEnum**](#StateEnum) |  |  [optional]
**startedAt** | [**Date**](Date.md) |  |  [optional]
**endedAt** | [**Date**](Date.md) |  |  [optional]
**expectedBytes** | **Long** |  |  [optional]
**files** | **List&lt;String&gt;** |  |  [optional]
**error** | **String** |  |  [optional]
**node** | **String** |  |  [optional]

<a name="KindEnum"></a>
## Enum: KindEnum
Name | Value
---- | -----
CHAT | &quot;CHAT&quot;
EMBEDDING | &quot;EMBEDDING&quot;
RANKER | &quot;RANKER&quot;
DECISION | &quot;DECISION&quot;
TEXT_TO_SPEECH | &quot;TEXT_TO_SPEECH&quot;
TRANSCRIPT | &quot;TRANSCRIPT&quot;

<a name="StoredKindEnum"></a>
## Enum: StoredKindEnum
Name | Value
---- | -----
CHAT | &quot;CHAT&quot;
EMBEDDING | &quot;EMBEDDING&quot;
RANKER | &quot;RANKER&quot;
DECISION | &quot;DECISION&quot;
TEXT_TO_SPEECH | &quot;TEXT_TO_SPEECH&quot;
TRANSCRIPT | &quot;TRANSCRIPT&quot;

<a name="StateEnum"></a>
## Enum: StateEnum
Name | Value
---- | -----
RUNNING | &quot;RUNNING&quot;
COMPLETED | &quot;COMPLETED&quot;
FAILED | &quot;FAILED&quot;
