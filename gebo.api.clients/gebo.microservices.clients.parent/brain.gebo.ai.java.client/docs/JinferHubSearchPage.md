# JinferHubSearchPage

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**kind** | [**KindEnum**](#KindEnum) |  |  [optional]
**filter** | **String** |  |  [optional]
**page** | **Integer** |  |  [optional]
**pageSize** | **Integer** |  |  [optional]
**models** | [**List&lt;JinferHubModel&gt;**](JinferHubModel.md) |  |  [optional]
**more** | **Boolean** |  |  [optional]
**searchable** | **Boolean** |  |  [optional]
**reachable** | **Boolean** |  |  [optional]
**note** | **String** |  |  [optional]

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
