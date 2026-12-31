# ContentsAclUpdateProgress

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**jobId** | **String** |  |  [optional]
**state** | [**StateEnum**](#StateEnum) |  |  [optional]
**total** | **Long** |  |  [optional]
**done** | **Long** |  |  [optional]
**failed** | **Long** |  |  [optional]
**kept** | **Long** |  |  [optional]
**restored** | **Long** |  |  [optional]
**dataSources** | **Integer** |  |  [optional]
**dataSourcesDone** | **Integer** |  |  [optional]
**dataSourcesBeingIngested** | **List&lt;String&gt;** |  |  [optional]
**errorMessage** | **String** |  |  [optional]
**lastMessage** | **Boolean** |  |  [optional]

<a name="StateEnum"></a>
## Enum: StateEnum
Name | Value
---- | -----
RUNNING | &quot;RUNNING&quot;
STOPPING | &quot;STOPPING&quot;
RESTORING | &quot;RESTORING&quot;
COMPLETED | &quot;COMPLETED&quot;
STOPPED | &quot;STOPPED&quot;
RESTORED | &quot;RESTORED&quot;
FAILED | &quot;FAILED&quot;
