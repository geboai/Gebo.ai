# JiraAdditionalSearchFilter

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**issueKeys** | **List&lt;String&gt;** |  |  [optional]
**summaryTerms** | **List&lt;String&gt;** |  |  [optional]
**summaryTermsMatchMode** | [**SummaryTermsMatchModeEnum**](#SummaryTermsMatchModeEnum) |  |  [optional]
**descriptionTerms** | **List&lt;String&gt;** |  |  [optional]
**descriptionTermsMatchMode** | [**DescriptionTermsMatchModeEnum**](#DescriptionTermsMatchModeEnum) |  |  [optional]
**commentTerms** | **List&lt;String&gt;** |  |  [optional]
**commentTermsMatchMode** | [**CommentTermsMatchModeEnum**](#CommentTermsMatchModeEnum) |  |  [optional]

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
