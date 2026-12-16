# GAgentConfig

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**code** | **String** |  |  [optional]
**description** | **String** |  |  [optional]
**userModified** | **String** |  |  [optional]
**userCreated** | **String** |  |  [optional]
**dateModified** | [**Date**](Date.md) |  |  [optional]
**dateCreated** | [**Date**](Date.md) |  |  [optional]
**agentType** | [**AgentTypeEnum**](#AgentTypeEnum) |  |  [optional]
**adaptedAgentNetworkCode** | **String** |  |  [optional]
**agentNetworkServiceCode** | **String** |  |  [optional]
**agentServiceId** | **String** |  | 
**mainLoopPromptUseCode** | **String** |  |  [optional]
**customLoopPrompt** | [**GPromptTemplateConfig**](GPromptTemplateConfig.md) |  |  [optional]
**subscribeAllTools** | **Boolean** |  |  [optional]
**agentRoleCode** | **String** |  |  [optional]
**useDefaultChatModel** | **Boolean** |  |  [optional]
**useChatModelWithUse** | [**UseChatModelWithUseEnum**](#UseChatModelWithUseEnum) |  |  [optional]
**chatModelReference** | [**GObjectRefGBaseChatModelConfig**](GObjectRefGBaseChatModelConfig.md) |  |  [optional]
**aclAliases** | **List&lt;Integer&gt;** |  |  [optional]
**aclInherited** | **Boolean** |  |  [optional]
**defaultConfiguration** | **Boolean** |  |  [optional]
**topP** | **Double** |  |  [optional]
**temperature** | **Double** |  |  [optional]
**thinking** | [**ThinkingEnum**](#ThinkingEnum) |  |  [optional]
**readOnly** | **Boolean** |  |  [optional]
**conditionsExpiry** | [**AgentConditionsExpiry**](AgentConditionsExpiry.md) |  |  [optional]
**accessibleGroups** | **List&lt;String&gt;** |  |  [optional]
**accessibleUsers** | **List&lt;String&gt;** |  |  [optional]
**accessibleToAll** | **Boolean** |  |  [optional]
**enabledFunctions** | **List&lt;String&gt;** |  |  [optional]
**excludedToolSources** | **List&lt;String&gt;** |  |  [optional]
**additionalToolSources** | **List&lt;String&gt;** |  |  [optional]
**libraryTypeIds** | **List&lt;String&gt;** |  |  [optional]
**subscribeAllLibraries** | **Boolean** |  |  [optional]
**excludedLibraryTypeIds** | **List&lt;String&gt;** |  |  [optional]
**toolsNeedingConfirmation** | **List&lt;String&gt;** |  |  [optional]
**toolsRequestedAsActions** | **List&lt;String&gt;** |  |  [optional]

<a name="AgentTypeEnum"></a>
## Enum: AgentTypeEnum
Name | Value
---- | -----
AGENT | &quot;AGENT&quot;
AGENTS_NETWORK | &quot;AGENTS_NETWORK&quot;

<a name="UseChatModelWithUseEnum"></a>
## Enum: UseChatModelWithUseEnum
Name | Value
---- | -----
CHAT | &quot;CHAT&quot;
INTERNAL_SERVICES | &quot;INTERNAL_SERVICES&quot;
ARCHITECT | &quot;ARCHITECT&quot;

<a name="ThinkingEnum"></a>
## Enum: ThinkingEnum
Name | Value
---- | -----
NO_THINKING | &quot;NO_THINKING&quot;
LOW_THINKING | &quot;LOW_THINKING&quot;
MEDIUM_THINKING | &quot;MEDIUM_THINKING&quot;
HIGH_THINKING | &quot;HIGH_THINKING&quot;
AUTO | &quot;AUTO&quot;
