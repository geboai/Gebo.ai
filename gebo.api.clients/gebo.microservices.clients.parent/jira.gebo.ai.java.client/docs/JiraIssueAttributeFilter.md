# JiraIssueAttributeFilter

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**projectCodes** | **List&lt;String&gt;** |  |  [optional]
**issuetypeCodes** | **List&lt;String&gt;** |  |  [optional]
**issueKeys** | **List&lt;String&gt;** |  |  [optional]
**summaryTerms** | **List&lt;String&gt;** |  |  [optional]
**summaryTermsMatchMode** | [**SummaryTermsMatchModeEnum**](#SummaryTermsMatchModeEnum) |  |  [optional]
**descriptionTerms** | **List&lt;String&gt;** |  |  [optional]
**descriptionTermsMatchMode** | [**DescriptionTermsMatchModeEnum**](#DescriptionTermsMatchModeEnum) |  |  [optional]
**commentTerms** | **List&lt;String&gt;** |  |  [optional]
**commentTermsMatchMode** | [**CommentTermsMatchModeEnum**](#CommentTermsMatchModeEnum) |  |  [optional]
**labels** | **List&lt;String&gt;** |  |  [optional]
**labelsMatchMode** | [**LabelsMatchModeEnum**](#LabelsMatchModeEnum) |  |  [optional]
**priorityCodes** | **List&lt;String&gt;** |  |  [optional]
**statusCodes** | **List&lt;String&gt;** |  |  [optional]
**open** | **Boolean** |  |  [optional]
**resolutions** | **List&lt;String&gt;** |  |  [optional]
**components** | **List&lt;String&gt;** |  |  [optional]
**parentKeys** | **List&lt;String&gt;** |  |  [optional]
**sprints** | **List&lt;String&gt;** |  |  [optional]
**affectedVersions** | **List&lt;String&gt;** |  |  [optional]
**fixVersions** | **List&lt;String&gt;** |  |  [optional]
**createdFrom** | **String** |  |  [optional]
**createdTo** | **String** |  |  [optional]
**updatedFrom** | **String** |  |  [optional]
**updatedTo** | **String** |  |  [optional]
**resolvedFrom** | **String** |  |  [optional]
**resolvedTo** | **String** |  |  [optional]
**dueFrom** | **String** |  |  [optional]
**dueTo** | **String** |  |  [optional]

<a name="SummaryTermsMatchModeEnum"></a>
## Enum: SummaryTermsMatchModeEnum
Name | Value
---- | -----
ANY | &quot;ANY&quot;
ALL | &quot;ALL&quot;

<a name="DescriptionTermsMatchModeEnum"></a>
## Enum: DescriptionTermsMatchModeEnum
Name | Value
---- | -----
ANY | &quot;ANY&quot;
ALL | &quot;ALL&quot;

<a name="CommentTermsMatchModeEnum"></a>
## Enum: CommentTermsMatchModeEnum
Name | Value
---- | -----
ANY | &quot;ANY&quot;
ALL | &quot;ALL&quot;

<a name="LabelsMatchModeEnum"></a>
## Enum: LabelsMatchModeEnum
Name | Value
---- | -----
ANY | &quot;ANY&quot;
ALL | &quot;ALL&quot;
