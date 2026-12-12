# GeboAiClient.AgentServiceDescriptor

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**serviceId** | **String** |  | [optional] 
**description** | **String** |  | [optional] 
**inputType** | **String** |  | [optional] 
**outputType** | **String** |  | [optional] 
**networkAgent** | **Boolean** |  | [optional] 
**routingAgent** | **Boolean** |  | [optional] 
**networkAdapter** | **Boolean** |  | [optional] 
**reactive** | **Boolean** |  | [optional] 
**adaptable** | **Boolean** |  | [optional] 
**messageSemantic** | **String** |  | [optional] 
**kind** | **String** |  | [optional] 
**buildingPrompts** | **Boolean** |  | [optional] 

<a name="MessageSemanticEnum"></a>
## Enum: MessageSemanticEnum

* `EXECUTE_AND_SHARE_RESULT` (value: `"EXECUTE_AND_SHARE_RESULT"`)
* `RESPONSE` (value: `"RESPONSE"`)


<a name="KindEnum"></a>
## Enum: KindEnum

* `ROUTER` (value: `"ROUTER"`)
* `FORWARDER` (value: `"FORWARDER"`)
* `RESPONDER` (value: `"RESPONDER"`)
* `NETWORK_ADAPTER` (value: `"NETWORK_ADAPTER"`)
* `WRITER` (value: `"WRITER"`)

