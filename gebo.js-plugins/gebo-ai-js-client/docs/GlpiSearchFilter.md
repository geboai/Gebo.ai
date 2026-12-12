# GeboAiClient.GlpiSearchFilter

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**itemKinds** | **[String]** |  | [optional] 
**entityIds** | **[Number]** |  | [optional] 
**ticketIds** | **[Number]** |  | [optional] 
**titleTerms** | **[String]** |  | [optional] 
**titleTermsMatchMode** | **String** |  | [optional] 
**contentTerms** | **[String]** |  | [optional] 
**contentTermsMatchMode** | **String** |  | [optional] 
**ticketStatuses** | **[String]** |  | [optional] 
**ticketTypes** | **[String]** |  | [optional] 
**priorities** | **[Number]** |  | [optional] 
**categoryNames** | **[String]** |  | [optional] 
**createdFrom** | **String** |  | [optional] 
**createdTo** | **String** |  | [optional] 

<a name="[ItemKindsEnum]"></a>
## Enum: [ItemKindsEnum]

* `TICKET` (value: `"TICKET"`)
* `KB_ARTICLE` (value: `"KB_ARTICLE"`)


<a name="TitleTermsMatchModeEnum"></a>
## Enum: TitleTermsMatchModeEnum

* `ANY` (value: `"ANY"`)
* `ALL` (value: `"ALL"`)


<a name="ContentTermsMatchModeEnum"></a>
## Enum: ContentTermsMatchModeEnum

* `ANY` (value: `"ANY"`)
* `ALL` (value: `"ALL"`)


<a name="[TicketStatusesEnum]"></a>
## Enum: [TicketStatusesEnum]

* `NEW` (value: `"NEW"`)
* `PROCESSING_ASSIGNED` (value: `"PROCESSING_ASSIGNED"`)
* `PROCESSING_PLANNED` (value: `"PROCESSING_PLANNED"`)
* `PENDING` (value: `"PENDING"`)
* `SOLVED` (value: `"SOLVED"`)
* `CLOSED` (value: `"CLOSED"`)
* `APPROVAL` (value: `"APPROVAL"`)


<a name="[TicketTypesEnum]"></a>
## Enum: [TicketTypesEnum]

* `INCIDENT` (value: `"INCIDENT"`)
* `REQUEST` (value: `"REQUEST"`)

