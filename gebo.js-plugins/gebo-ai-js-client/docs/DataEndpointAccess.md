# GeboAiClient.DataEndpointAccess

## Properties
Name | Type | Description | Notes
------------ | ------------- | ------------- | -------------
**grantedBy** | **String** |  | [optional] 
**scope** | **String** |  | [optional] 
**mechanism** | **String** |  | [optional] 
**grant** | **String** |  | [optional] 
**accessibleToAll** | **Boolean** |  | [optional] 
**users** | **[String]** |  | [optional] 
**groups** | **[String]** |  | [optional] 
**aclAliases** | **[Number]** |  | [optional] 
**aclEntries** | [**[AclEntry]**](AclEntry.md) |  | [optional] 
**administrators** | **Boolean** |  | [optional] 
**note** | **String** |  | [optional] 

<a name="MechanismEnum"></a>
## Enum: MechanismEnum

* `USERS_GROUPS` (value: `"USERS_GROUPS"`)
* `CONTENT` (value: `"CONTENT"`)
* `ACL_ONLY` (value: `"ACL_ONLY"`)

