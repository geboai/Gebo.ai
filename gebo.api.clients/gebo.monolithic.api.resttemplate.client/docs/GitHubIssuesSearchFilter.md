# GitHubIssuesSearchFilter

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**owners** | **List&lt;String&gt;** |  |  [optional]
**repositories** | **List&lt;String&gt;** |  |  [optional]
**textTerms** | **List&lt;String&gt;** |  |  [optional]
**textTermsMatchMode** | [**TextTermsMatchModeEnum**](#TextTermsMatchModeEnum) |  |  [optional]
**kind** | [**KindEnum**](#KindEnum) |  |  [optional]
**numbers** | **List&lt;Integer&gt;** |  |  [optional]
**open** | **Boolean** |  |  [optional]
**labels** | **List&lt;String&gt;** |  |  [optional]
**author** | **String** |  |  [optional]
**assignee** | **String** |  |  [optional]
**assignedToMe** | **Boolean** |  |  [optional]
**createdFrom** | **String** |  |  [optional]
**createdTo** | **String** |  |  [optional]
**updatedFrom** | **String** |  |  [optional]
**updatedTo** | **String** |  |  [optional]

<a name="TextTermsMatchModeEnum"></a>
## Enum: TextTermsMatchModeEnum
Name | Value
---- | -----
ANY | &quot;ANY&quot;
ALL | &quot;ALL&quot;

<a name="KindEnum"></a>
## Enum: KindEnum
Name | Value
---- | -----
ISSUE | &quot;ISSUE&quot;
PULL_REQUEST | &quot;PULL_REQUEST&quot;
