# GJinferChatModelConfig

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**code** | **String** |  |  [optional]
**description** | **String** |  |  [optional]
**userModified** | **String** |  |  [optional]
**userCreated** | **String** |  |  [optional]
**dateModified** | [**Date**](Date.md) |  |  [optional]
**dateCreated** | [**Date**](Date.md) |  |  [optional]
**modelTypeCode** | **String** |  |  [optional]
**defaultModel** | **Boolean** |  |  [optional]
**apiSecretCode** | **String** |  |  [optional]
**choosedModel** | [**GJinferChatModelChoice**](GJinferChatModelChoice.md) |  |  [optional]
**baseUrl** | **String** |  |  [optional]
**contextLength** | **Integer** |  |  [optional]
**topP** | **Double** |  |  [optional]
**accessibleGroups** | **List&lt;String&gt;** |  |  [optional]
**accessibleUsers** | **List&lt;String&gt;** |  |  [optional]
**accessibleToAll** | **Boolean** |  |  [optional]
**aclAliases** | **List&lt;Integer&gt;** |  |  [optional]
**temperature** | **Double** |  |  [optional]
**forUses** | [**List&lt;ForUsesEnum&gt;**](#List&lt;ForUsesEnum&gt;) |  |  [optional]
**features** | [**List&lt;FeaturesEnum&gt;**](#List&lt;FeaturesEnum&gt;) |  |  [optional]
**thinking** | [**ThinkingEnum**](#ThinkingEnum) |  |  [optional]
**maxGeneratedTokens** | **Integer** |  |  [optional]
**inputModalities** | [**List&lt;InputModalitiesEnum&gt;**](#List&lt;InputModalitiesEnum&gt;) |  |  [optional]
**companions** | **Map&lt;String, String&gt;** |  |  [optional]
**contextCapacity** | **Integer** |  |  [optional]
**retainedSessions** | **Integer** |  |  [optional]
**topK** | **Integer** |  |  [optional]
**minP** | **Double** |  |  [optional]
**seed** | **Long** |  |  [optional]
**maxReasoningTokens** | **Integer** |  |  [optional]
**speculationDepth** | **Integer** |  |  [optional]

<a name="List<ForUsesEnum>"></a>
## Enum: List&lt;ForUsesEnum&gt;
Name | Value
---- | -----
CHAT | &quot;CHAT&quot;
INTERNAL_SERVICES | &quot;INTERNAL_SERVICES&quot;

<a name="List<FeaturesEnum>"></a>
## Enum: List&lt;FeaturesEnum&gt;
Name | Value
---- | -----
CHAT | &quot;CHAT&quot;
REASONING | &quot;REASONING&quot;
STRUCTURED_OUTPUT | &quot;STRUCTURED_OUTPUT&quot;
MULTIMEDIA | &quot;MULTIMEDIA&quot;
FUNCTION_CALLING | &quot;FUNCTION_CALLING&quot;

<a name="ThinkingEnum"></a>
## Enum: ThinkingEnum
Name | Value
---- | -----
NO_THINKING | &quot;NO_THINKING&quot;
LOW_THINKING | &quot;LOW_THINKING&quot;
MEDIUM_THINKING | &quot;MEDIUM_THINKING&quot;
HIGH_THINKING | &quot;HIGH_THINKING&quot;
AUTO | &quot;AUTO&quot;

<a name="List<InputModalitiesEnum>"></a>
## Enum: List&lt;InputModalitiesEnum&gt;
Name | Value
---- | -----
TEXT | &quot;TEXT&quot;
IMAGE | &quot;IMAGE&quot;
AUDIO | &quot;AUDIO&quot;
VIDEO | &quot;VIDEO&quot;
DOCUMENT | &quot;DOCUMENT&quot;
