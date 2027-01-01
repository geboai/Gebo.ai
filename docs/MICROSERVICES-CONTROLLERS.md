# Microservices — Controllers by Service

Generated from each running microservice's live `/v3/api-docs` (springdoc), after building every image with `-P docker,swagger-on` and bringing up `dockers/gebo.microservices/docker-compose.yml`. One section per service; controllers are grouped by their springdoc `tag`, which springdoc derives 1:1 from the `@RestController` class name (kebab-case).

**Base path note:** this checkout serves backends under a `server.servlet.context-path` (e.g. `/brain`); every path below already includes it.

### What changed this round

Regenerated on 1 January 2027, `brain` only, for the choice of the model that hears the spoken
questions, from its live spec.

- **`brain`: still 111 controllers and 568 endpoints.** `ModelProviderCapabilities` carries
  `listeningModel` and `speakingModel`, the names of the models of the chat's voice.

The brain clients (Java, Angular, JavaScript) were regenerated in the same pass.

Regenerated on 1 January 2027, `brain` only, for the check of what models do with voice, from its
live spec.

- **`brain`: still 111 controllers, 565 → 568 endpoints.** New: `checkChatModelHearing` on
  `chat-models-controller`, `checkTextToSpeechModelVoice` on `text-to-speech-models-controller` and
  `checkTranscriptModelHearing` on `transcript-models-controller`. New schema: `GModelVoiceCheck`,
  on the configurations of these models; `ModelProviderCapabilities` carries `recordingMimeType`.

The brain clients (Java, Angular, JavaScript) were regenerated in the same pass.

Regenerated on 31 December 2026, `brain` only, for the update of the access rights of contents
already ingested, from its live spec.

- **`brain`: 110 → 111 controllers, 561 → 565 endpoints.** New: `contents-acl-update-controller`,
  that tells whether contents have to be updated, starts and stops the update and streams its
  progress.

The brain clients (Java, Angular, JavaScript) were regenerated in the same pass.

Regenerated on 29 December 2026, `brain` only, for the opening of the conversations of a chat
pipeline. The service was built with `swagger-on` and run in its container beside the registry,
`heimdall` and the infrastructure; its section and its row of the summary were written by the
generator from its live spec, every other section is as it was.

- **`brain`: still 110 controllers, 559 → 561 endpoints.** Two operations are new on
  `gebo-chat-pipelines-controller`: `getConversationOpening`, the introduction and the suggested
  first questions a pipeline opens its conversations with, and `generateConversationOpening`,
  which writes them on the fly in the language asked. New schemas: `ConversationOpening` and
  `ConversationOpeningSuggestion`.

The two brain clients (`brain.gebo.ai.java.client`, `brain.gebo.ai.angular.client`) and the
brain JavaScript client were regenerated in the same pass.

Regenerated on 23 December 2026, every service, on `feature/repackaging` (2.0.0.0-SNAPSHOT),
after the build systems and the software artifacts were removed. The 26 images were built with
`swagger-on` and the stack was brought up in two halves beside the infrastructure, the registry
and `heimdall`; every section and every row of the summary were written by the generator from
the live spec of its service.

- **`brain`: 111 → 110 controllers, 561 → 559 endpoints.** Gone: `build-systems-controller`
  with its two operations.
- **Schemas.** `brain` and the 17 content handler services (`aws-s3`, `confluence`, `filesystem`,
  `git`, `github`, `glpi`, `googledrive`, `integration`, `jira`, `mcpclient`, `openproject`,
  `redmine`, `sharepoint`, `uploads`, `userspace`, `webdav`, `zammad`) no longer carry
  `BuildSystemRef` and the `buildSystemsRefs` property of the data sources; `brain` also lost
  `GBuildSystem`, `GBuildSystemType` and `GAbstractBuildSystemConfig`. No other path, schema or
  operation changed on any service.
- The aggregations of Maven modules made before this pass (the ranker API into the LLM
  abstraction layer, the chat and agents layers, the agent protocols) left every service as it
  was.
- **After this pass (24 December 2026), not a new pass over live specs.** The other
  aggregations of Maven modules were each checked on the built applications: the classes, the
  request mappings and the Spring registrations packed in every service were read and compared
  with the ones before the aggregation, and no mapping changed on any service. `brain` then
  gained the open chat pipeline and its prompts (no controller), now part of
  `gebo.architecture.chat.agents.layer`: its request mappings are the same, and `getUIConfig` of
  `gebo-user-chats-controller` can now answer that open chat is available there.

Every microservice client (Java and Angular) and the brain JavaScript client were regenerated
from the same specs.

Regenerated on 17 December 2026, `brain` and `heimdall` only, for the config monster. Each service
was built with `swagger-on` and run alone as a Java process; its section and its row of the
summary were written by the generator from its live spec, every other section is as it was.

- **`brain`: 110 → 111 controllers, 556 → 560 endpoints.** New: `config-monster-controller`, the
  chat pipelines that help the administrators to configure the platform, three operations.
  `ChatModelsController.getChatModelRolesSupport` had reached brain without a pass of its own.
- **`heimdall`: 22 → 24 controllers, 71 → 83 endpoints.** New: `setMyLanguage` of the signed-in
  user. The two controllers of the notifications and the `GITHUB_APP` and `X509_CERTIFICATE`
  secrets had reached heimdall without a pass of their own.

The brain and heimdall clients and the brain JavaScript client were regenerated in the same pass.

Changed on 15 December 2026, `brain` only, without a pass of the generator: the web services
registered as tools (from an OpenAPI description or from a WSDL) are no longer part of this
repository, so the sections of their two controllers were taken out by hand and the counts of
`brain` lowered by what they held.

- **`brain`: 112 → 110 controllers, 570 → 556 endpoints.** Gone: `open-api-service-config-controller`
  and `soap-service-config-controller`, seven operations each.

The stubs of the two controllers were taken out of the two brain clients
(`brain.gebo.ai.java.client`, `brain.gebo.ai.angular.client`) and of the brain JavaScript client
the same way.

Regenerated on 13 December 2026, `brain` only, for the hidden networks of agents and prompt
templates and the copy of a prompt template. The service was built with `swagger-on` and run alone
as a Java process; its section and its row of the summary were written by the generator from its
live spec, every other section is as it was.

- **`brain`: still 112 controllers, 569 → 570 endpoints.** One operation is new:
  `GeboAdminPromptsController.copyPromptConfig`, the copy of a prompt template under a new prompt
  use. `GAgentsNetwork` and `GPromptTemplateConfig` carry the `hidden` flag.

The two brain clients (`brain.gebo.ai.java.client`, `brain.gebo.ai.angular.client`) and the
brain JavaScript client were regenerated in the same pass.

Regenerated on 13 December 2026, `brain` only, after chat models lost their access list. The
service was built with `swagger-on` and run alone as a Java process; its section and its row of
the summary were written by the generator from its live spec, every other section is as it was.

- **`brain`: 111 → 112 controllers, 562 → 569 endpoints.** New: `soap-service-config-controller`, the SOAP web services configuration, which reached brain without a pass of its own.
  The chat model configurations no longer carry `accessibleUsers`, `accessibleGroups`,
  `accessibleToAll` and `aclAliases`; the secret types gain `GITHUB_APP` and `X509_CERTIFICATE`.

The two brain clients (`brain.gebo.ai.java.client`, `brain.gebo.ai.angular.client`) and the
brain JavaScript client were regenerated in the same pass.

Regenerated on 13 December 2026, `github` only, for the GitHub search services. The service
was built with `swagger-on` and run alone as a Java process; its section and its row of the
summary were written by the generator from its live spec, every other section is as it was.

- **`github`: first section, 11 controllers, 81 endpoints.** Besides the systems, browsing,
  publishing and job controllers of a content handler, it hosts three search services:
  `GitHubCodeSearchServiceController` (source code), `GitHubIssuesSearchServiceController`
  (issues and pull requests) and `GitHubDiscussionsSearchServiceController` (discussions),
  each with the generic search paths brain's search clients call.

The two GitHub clients (`github.gebo.ai.java.client`, `github.gebo.ai.angular.client`) were
regenerated in the same pass.

Regenerated on 12 December 2026, `brain` only, for the NestDaddy web search provider. The
service was built with `swagger-on` and run alone as a Java process; its section and its row of
the summary were written by the generator from its live spec, every other section is as it was.

- **`brain`: 106 → 111 controllers, 543 → 562 endpoints.** New:
  `NestdaddySearchConfigurationController`, the settings of the NestDaddy web search provider
  (same operations as the other web search providers: list, search by code, insert, update,
  delete, status and the fast setup, which tests the key with one search before storing it).
  Its key also switches on the NestDaddy news search and news feeds, which have no endpoint of
  their own. The rest is what develop added since the last brain pass and its clients lacked:
  the human-in-the-loop and action requests controllers, the OpenAPI services configuration.

The two brain clients (`brain.gebo.ai.java.client`, `brain.gebo.ai.angular.client`) and the
brain JavaScript client were regenerated in the same pass.

Regenerated on 1 December 2026, `heimdall` only, for the OAuth2 configuration dropdown of the
MCP server and remote A2A agent forms. The service was built with `swagger-on` and run alone as
a Java process; its section and its row of the summary were written by the generator from its
live spec, every other section is as it was.

- **`heimdall`: still 21 controllers, 68 → 69 endpoints.** One operation is new:
  `OAuth2AdminController.getOauth2Configurations`, every OAuth2 configuration of both
  purposes, which the client-credentials grant of those two forms can use.

The two heimdall clients (`heimdall.gebo.ai.java.client`, `heimdall.gebo.ai.angular.client`)
were regenerated in the same pass: they carry the operation and its model
`Oauth2ConfigurationInfo`.

Regenerated on 30 November 2026, `brain` only, on develop after #454 (web search
connection checks), #457 and #458. The service was built with `swagger-on` and run alone as a
Java process; its section and its row of the summary were written by the generator from its
live spec, every other section is as it was.

- **`brain`: still 99 controllers and 500 endpoints.** The two waiting-conditions
  administration operations are listed under the names they have had since the unique
  operationIds (`adminAbandon`, `adminGoOnWithout`, formerly `abandon_1` and `goOnWithout_1`).
- Since #454 the five web search configuration controllers (Brave, Google, SearXNG, SerpApi,
  Tavily) answer `insert…`, `update…` and `fastInsert…` with an `OperationStatus` carrying the
  connection check's messages instead of the bare credentials: same paths and operations, new
  return types.

The two brain clients (`brain.gebo.ai.java.client`, `brain.gebo.ai.angular.client`) were
regenerated in the same pass: they now carry those return types.

Regenerated on 29 November 2026, `heimdall` only, after the OAuth2 user matching (#455). The
service was built with `swagger-on` and run alone as a Java process; its section and its row
of the summary were written by the generator from its live spec, every other section is as it
was.

- **`heimdall`: 25 → 21 controllers, 102 → 68 endpoints.** One operation is new:
  `OAuth2AdminController.getOauth2LoginConfigurations`, the login configurations a user can be
  bound to. The four cluster controllers (`acl-aliases`, `secrets`, `security-directory`,
  `users-admin`, 35 endpoints) are no longer listed: since #441 the specs leave out
  `/api/cluster/**`, and this section had not been regenerated since. They are still served,
  for the other services only. #455 added seven of them: `findUserByOauth2Subject`,
  `findUsersByEmail` and `countUsersOfOauth2Configuration` on both
  `/api/cluster/SecurityController` and `/api/cluster/SecurityController/UsersAdmin`, and
  `recordOauth2Identity` on the latter.
- The users and OAuth2 administration models changed without changing an operation: a user's
  e-mail, login configuration and permanent id, the matching and the user count of an OAuth2
  configuration, the optional password of an inserted user.

The two heimdall clients (`heimdall.gebo.ai.java.client`, `heimdall.gebo.ai.angular.client`)
were regenerated in the same pass.

Regenerated on 28 November 2026 from `feature/ticketing-systems-handlers-impl` (develop
1.0.7.0-SNAPSHOT), every service built with `swagger-on` and run in four batches beside the
infrastructure, `eureka`, `heimdall` and `gateway`, as in the round below. The specs of each
batch were saved while it ran and the tables written from the saved copies.

- **Four new ticketing content handlers**, each with 9 controllers and 46 endpoints:
  `redmine` (13021), `glpi` (13022), `openproject` (13023) and `zammad` (13024). Their
  controllers are the ones every remote content handler serves (browsing, systems, search
  service, publishing, job launching, contents reset, document streaming, messaging
  topology, form metadata), named after the product.
- **`brain`: 499 → 500 endpoints**, controllers still 99: the sampling and reasoning
  parameters each chat model accepts (`ChatModelsController.getChatModelParametersSupport`).
- **`tyr`: 18 → 20 endpoints**, controllers still 10: the spreadsheet export of the LLM usage,
  for administrators (`LLMSUsageAdminLevelController.exportExcel`) and for users
  (`LLMSUsageUserLevelController.exportExcel`).

The four services got their clients in the same pass (`<name>.gebo.ai.java.client` and
`<name>.gebo.ai.angular.client`, registered in both aggregators). The clients of `brain` and
`tyr` were not regenerated, so they still lack the three operations above.

Regenerated on 25 November 2026 from `fix/audit-corrections` (develop 1.0.7.0-SNAPSHOT), every
service built with `swagger-on` and run in four batches beside the infrastructure, `eureka` and
`heimdall`, rather than all together. `brain` goes from 490 to 499 endpoints, its
controllers still 99: the chat models' inputs and the kinds of file sent to the models
(`ChatModelsController`: `getChatModelsInputs`, `getCarriedMediaTypes`,
`getFileKindsSentToModels`, `applyModelsMetadataInputModalities`), the files a chat wrote
(`GeboChatLibrariesController.getChatWrittenFiles`), the uploads that open a chat and the file
types a chat accepts (`GeboUserChatUploadsController`: `acceptedFileTypes`,
`chatSessionCreateWithUpload`, `ragChatSessionCreateWithUpload`) and the time a request to an
MCP server waits by default (`McpClientConfigController.getDefaultRequestTimeoutSeconds`). The
sections of every other service came out as they were in the round below.

Regenerated on 16 November 2026 from `feature/spring-platforms-upgrade` (Spring Boot 4.2.0-RC2,
Spring AI 2.1.0-RC2) rebased on develop 1.0.7.0-SNAPSHOT. The previous round was the one that
added the web search providers to `brain`. Since then the following has changed:

- **`brain`: 70 → 99 controllers, 321 → 490 endpoints.**
  - New from this branch: the decision models (`DecisionModelsController`, plus the OpenAI,
    Ollama and generic OpenAI-compatible configuration controllers).
  - New from develop:
    - the agents' waiting conditions (`WaitingConditionsController`,
      `WaitingConditionsAdminController`, `NetworkOfAgentsConditionEventsController`);
    - chat libraries, chat rules (user and admin), chat pipelines tooling and the default
      agentic chat networks;
    - A2A (client configuration and server admin);
    - provider deals, data-flow meta info, language and UI text resources, the Neo4j module
      setup;
    - the Bedrock (6), Google Vertex (2), Mistral AI (2) and DeepSeek model configuration
      controllers.
  - Gone: `GeboAdvancedSetupStatusController` and `GeboVectorStoreConfigurationController`,
    both removed from the code.
- **`heimdall`: 18 → 25 controllers.**
  - Added: the live sessions (`SessionController`, `SessionsAdminController`), the installation
    and users-admin cluster controllers, the system messages (user and admin) and
    `SecurityHeaderDataCompletionController`.
  - Gone: `GeboAdvancedSetupStatusController`.
- **`gateway`: 0 → 1.** It now serves `/public/ClientsTopologyProviderController`, the
  topology the clients read. It is no longer a pure proxy with nothing of its own.
- **Every backend** now exposes `GeboAngularFormGroupMetaInfoController`.
- **Controllers that moved off the content services:**
  - The 14 content and ingestion services no longer expose `IngestionFileTypesLibraryController`.
  - `mcpclient` no longer exposes `McpClientConfigController`.
  - Both were already dropped from their clients on 23 September.
- **Smaller additions:** `graphicator` gains `GraphRagConfigurationController`, `uploads` gains
  `UploadsBrowsingController`, `tyr` gains `GeboModulesConfigController`.

The 42 clients under `gebo.api.clients/gebo.microservices.clients.parent` were regenerated in
the same pass. Only brain, heimdall and tyr changed beyond the generation dates (for tyr, the
`DECISION` model type); the others already matched their services.


## Summary

| Service | Port | Context-path | Controllers | Endpoints |
|---|---|---|---|---|
| gateway.gebo.ai | 13000 | `—` | 1 | 1 |
| brain.gebo.ai | 13001 | `/brain` | 111 | 568 |
| vectorizator.gebo.ai | 13002 | `/vectorizator` | 3 | 6 |
| graphicator.gebo.ai | 13003 | `/graphicator` | 3 | 13 |
| chunker.gebo.ai | 13004 | `/chunker` | 5 | 18 |
| git.gebo.ai | 13005 | `/git` | 7 | 23 |
| filesystem.gebo.ai | 13006 | `/filesystem` | 9 | 31 |
| uploads.gebo.ai | 13007 | `/uploads` | 9 | 31 |
| userspace.gebo.ai | 13008 | `/userspace` | 8 | 30 |
| sharepoint.gebo.ai | 13009 | `/sharepoint` | 9 | 46 |
| confluence.gebo.ai | 13010 | `/confluence` | 9 | 46 |
| jira.gebo.ai | 13011 | `/jira` | 9 | 46 |
| aws-s3.gebo.ai | 13012 | `/aws-s3` | 8 | 27 |
| googledrive.gebo.ai | 13013 | `/googledrive` | 10 | 44 |
| mcpclient.gebo.ai | 13014 | `/mcpclient` | 8 | 22 |
| integration.gebo.ai | 13015 | `/integration` | 8 | 20 |
| fulltextor.gebo.ai | 13016 | `/fulltextor` | 2 | 4 |
| eureka.gebo.ai | 13017 | `—` | 0 | 0 |
| heimdall.gebo.ai | 13018 | `/heimdall` | 24 | 83 |
| tyr.gebo.ai | 13019 | `/tyr` | 10 | 20 |
| webdav.gebo.ai | 13020 | `/webdav` | 8 | 29 |
| redmine.gebo.ai | 13021 | `/redmine` | 9 | 46 |
| glpi.gebo.ai | 13022 | `/glpi` | 9 | 46 |
| openproject.gebo.ai | 13023 | `/openproject` | 9 | 46 |
| zammad.gebo.ai | 13024 | `/zammad` | 9 | 46 |
| github.gebo.ai | 13025 | `/github` | 11 | 81 |


## gateway.gebo.ai — port 13000 (`gateway-gebo-ai`)

1 controller(s), 1 endpoint(s):


### `clients-topology-provider-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/public/ClientsTopologyProviderController` | getClientsTopology |

## brain.gebo.ai.gebo.ai — port 13001 (`brain-gebo-ai`) — context-path `/brain`

111 controller(s), 568 endpoint(s):


### `a-2-a-client-config-controller`
| Method | Path | Operation |
|---|---|---|
| DELETE | `/brain/api/admin/A2AClientConfigController/deleteA2AAgent` | deleteA2AClientConfig |
| GET | `/brain/api/admin/A2AClientConfigController/findByCode` | findByCodeA2AClientConfig |
| POST | `/brain/api/admin/A2AClientConfigController/insertA2AAgent` | insertA2AClientConfig |
| GET | `/brain/api/admin/A2AClientConfigController/list` | listA2AClientConfig |
| POST | `/brain/api/admin/A2AClientConfigController/refreshAgentCard` | refreshAgentCardA2AClientConfig |
| POST | `/brain/api/admin/A2AClientConfigController/testAndDiscovery` | testAndDiscoveryA2AClientConfig |
| POST | `/brain/api/admin/A2AClientConfigController/updateA2AAgent` | updateA2AClientConfig |

### `action-requests-admin-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/ActionRequestsAdminController/allDecidedActionRequests` | allDecidedActionRequests |

### `action-requests-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/users/ActionRequestsController/conversationActionRequests` | conversationActionRequests |
| GET | `/brain/api/users/ActionRequestsController/decidedActionRequests` | decidedActionRequests |

### `agentic-chat-default-networks-admin-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/AgenticChatDefaultNetworksAdminController/getAgenticChatDefaultNetworks` | getAgenticChatDefaultNetworks |
| GET | `/brain/api/admin/AgenticChatDefaultNetworksAdminController/getChoosableChatNetworksOfAgents` | getChoosableChatNetworksOfAgents |
| GET | `/brain/api/admin/AgenticChatDefaultNetworksAdminController/isAgenticChatNetworksEnabled` | isAgenticChatNetworksEnabled |
| POST | `/brain/api/admin/AgenticChatDefaultNetworksAdminController/resetAgenticChatDefaultNetwork` | resetAgenticChatDefaultNetwork |
| POST | `/brain/api/admin/AgenticChatDefaultNetworksAdminController/setAgenticChatDefaultNetwork` | setAgenticChatDefaultNetwork |

### `anthropic-chat-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/AnthropicChatModelsConfigurationController/deleteAnthropicChatModelConfig` | deleteAnthropicChatModelConfig |
| GET | `/brain/api/admin/AnthropicChatModelsConfigurationController/findAnthropicChatModelConfigByCode` | findAnthropicChatModelConfigByCode |
| POST | `/brain/api/admin/AnthropicChatModelsConfigurationController/getAnthropicModels` | getAnthropicChatModels |
| POST | `/brain/api/admin/AnthropicChatModelsConfigurationController/insertAnthropicChatModelConfig` | insertAnthropicChatModelConfig |
| POST | `/brain/api/admin/AnthropicChatModelsConfigurationController/updateAnthropicChatModelConfig` | updateAnthropicChatModelConfig |

### `bedrock-chat-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/BedrockChatModelsConfigurationController/deleteBedrockChatModelConfig` | deleteBedrockChatModelConfig |
| GET | `/brain/api/admin/BedrockChatModelsConfigurationController/findBedrockChatModelConfigByCode` | findBedrockChatModelConfigByCode |
| POST | `/brain/api/admin/BedrockChatModelsConfigurationController/getBedrockChatModels` | getBedrockChatModels |
| POST | `/brain/api/admin/BedrockChatModelsConfigurationController/insertBedrockChatModelConfig` | insertBedrockChatModelConfig |
| POST | `/brain/api/admin/BedrockChatModelsConfigurationController/updateBedrockChatModelConfig` | updateBedrockChatModelConfig |

### `bedrock-embedding-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/BedrockEmbeddingModelsConfigurationController/deleteBedrockEmbeddingModelConfig` | deleteBedrockEmbeddingModelConfig |
| GET | `/brain/api/admin/BedrockEmbeddingModelsConfigurationController/findBedrockEmbeddingModelConfigByCode` | findBedrockEmbeddingModelConfigByCode |
| POST | `/brain/api/admin/BedrockEmbeddingModelsConfigurationController/getBedrockEmbeddingModels` | getBedrockEmbeddingModels |
| POST | `/brain/api/admin/BedrockEmbeddingModelsConfigurationController/insertBedrockEmbeddingModelConfig` | insertBedrockEmbeddingModelConfig |
| POST | `/brain/api/admin/BedrockEmbeddingModelsConfigurationController/updateBedrockEmbeddingModelConfig` | updateBedrockEmbeddingModelConfig |

### `bedrock-image-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/BedrockImageModelsConfigurationController/deleteBedrockImageModelConfig` | deleteBedrockImageModelConfig |
| GET | `/brain/api/admin/BedrockImageModelsConfigurationController/findBedrockImageModelConfigByCode` | findBedrockImageModelConfigByCode |
| POST | `/brain/api/admin/BedrockImageModelsConfigurationController/getBedrockImageModels` | getBedrockImageModels |
| POST | `/brain/api/admin/BedrockImageModelsConfigurationController/insertBedrockImageModelConfig` | insertBedrockImageModelConfig |
| POST | `/brain/api/admin/BedrockImageModelsConfigurationController/updateBedrockImageModelConfig` | updateBedrockImageModelConfig |

### `bedrock-ranker-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/BedrockRankerModelsConfigurationController/deleteBedrockRankerModelConfig` | deleteBedrockRankerModelConfig |
| GET | `/brain/api/admin/BedrockRankerModelsConfigurationController/findBedrockRankerModelConfigByCode` | findBedrockRankerModelConfigByCode |
| POST | `/brain/api/admin/BedrockRankerModelsConfigurationController/getBedrockRankerModels` | getBedrockRankerModels |
| POST | `/brain/api/admin/BedrockRankerModelsConfigurationController/insertBedrockRankerModelConfig` | insertBedrockRankerModelConfig |
| POST | `/brain/api/admin/BedrockRankerModelsConfigurationController/updateBedrockRankerModelConfig` | updateBedrockRankerModelConfig |

### `bedrock-text-to-speech-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/BedrockTextToSpeechModelsConfigurationController/deleteBedrockTextToSpeechModelConfig` | deleteBedrockTextToSpeechModelConfig |
| GET | `/brain/api/admin/BedrockTextToSpeechModelsConfigurationController/findBedrockTextToSpeechModelConfigByCode` | findBedrockTextToSpeechModelConfigByCode |
| POST | `/brain/api/admin/BedrockTextToSpeechModelsConfigurationController/getBedrockTextToSpeechModels` | getBedrockTextToSpeechModels |
| POST | `/brain/api/admin/BedrockTextToSpeechModelsConfigurationController/insertBedrockTextToSpeechModelConfig` | insertBedrockTextToSpeechModelConfig |
| POST | `/brain/api/admin/BedrockTextToSpeechModelsConfigurationController/updateBedrockTextToSpeechModelConfig` | updateBedrockTextToSpeechModelConfig |

### `bedrock-transcript-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/BedrockTranscriptModelsConfigurationController/deleteBedrockTranscriptModelConfig` | deleteBedrockTranscriptModelConfig |
| GET | `/brain/api/admin/BedrockTranscriptModelsConfigurationController/findBedrockTranscriptModelConfigByCode` | findBedrockTranscriptModelConfigByCode |
| POST | `/brain/api/admin/BedrockTranscriptModelsConfigurationController/getBedrockTranscriptModels` | getBedrockTranscriptModels |
| POST | `/brain/api/admin/BedrockTranscriptModelsConfigurationController/insertBedrockTranscriptModelConfig` | insertBedrockTranscriptModelConfig |
| POST | `/brain/api/admin/BedrockTranscriptModelsConfigurationController/updateBedrockTranscriptModelConfig` | updateBedrockTranscriptModelConfig |

### `brave-search-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/BraveSearchConfigurationController/deleteGBraveSearchApiCredentials` | deleteGBraveSearchApiCredentials |
| POST | `/brain/api/admin/BraveSearchConfigurationController/fastInsertBraveSearchApiCredentials` | fastInsertBraveSearchApiCredentials |
| GET | `/brain/api/admin/BraveSearchConfigurationController/getBraveSearchApiCredentials` | getBraveSearchApiCredentials |
| GET | `/brain/api/admin/BraveSearchConfigurationController/getBraveSearchStatus` | getBraveSearchStatus |
| POST | `/brain/api/admin/BraveSearchConfigurationController/insertGBraveSearchApiCredentials` | insertGBraveSearchApiCredentials |
| GET | `/brain/api/admin/BraveSearchConfigurationController/searchGBraveSearchApiCredentialsByCode` | searchGBraveSearchApiCredentialsByCode |
| POST | `/brain/api/admin/BraveSearchConfigurationController/updateGBraveSearchApiCredentials` | updateGBraveSearchApiCredentials |

### `chat-models-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/ChatModelsController/applyModelsMetadataInputModalities` | applyModelsMetadataInputModalities |
| POST | `/brain/api/admin/ChatModelsController/checkChatModelHearing` | checkChatModelHearing |
| GET | `/brain/api/admin/ChatModelsController/getCarriedMediaTypes` | getCarriedMediaTypes |
| POST | `/brain/api/admin/ChatModelsController/getChatModelParametersSupport` | getChatModelParametersSupport |
| POST | `/brain/api/admin/ChatModelsController/getChatModelRolesSupport` | getChatModelRolesSupport |
| GET | `/brain/api/admin/ChatModelsController/getChatModelTypes` | getChatModelTypes |
| GET | `/brain/api/admin/ChatModelsController/getChatModelsInputs` | getChatModelsInputs |
| GET | `/brain/api/admin/ChatModelsController/getFileKindsSentToModels` | getFileKindsSentToModels |
| GET | `/brain/api/admin/ChatModelsController/getRuntimeConfiguredChatModels` | getRuntimeConfiguredChatModels |

### `chat-models-lookup-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/users/ChatModelsLookupController/getChatModelTypesLookup` | getChatModelTypesLookup |
| GET | `/brain/api/users/ChatModelsLookupController/getDefaultChatModel` | getDefaultChatModel |
| GET | `/brain/api/users/ChatModelsLookupController/getRuntimeConfiguredChatModelsLookup` | getRuntimeConfiguredChatModelsLookup |

### `company-systems-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/CompanySystemsController/getContentSystem` | getContentSystem |
| GET | `/brain/api/admin/CompanySystemsController/getContentSystemType` | getContentSystemType |
| GET | `/brain/api/admin/CompanySystemsController/getContentSystemTypes()` | getContentSystemTypes |
| GET | `/brain/api/admin/CompanySystemsController/getContentSystems` | getContentSystems |
| GET | `/brain/api/admin/CompanySystemsController/getProjectEndpoint` | getProjectEndpoint |
| POST | `/brain/api/admin/CompanySystemsController/getProjectEndpointByObjectRef` | getProjectEndpointByObjectRef |
| POST | `/brain/api/admin/CompanySystemsController/getProjectEndpointSystemInfos` | getProjectEndpointSystemInfos |

### `config-monster-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/ConfigMonsterController/createConfigMonsterChat` | createConfigMonsterChat |
| GET | `/brain/api/admin/ConfigMonsterController/getConfigMonsterPipelines` | getConfigMonsterPipelines |
| GET | `/brain/api/admin/ConfigMonsterController/getMyConfigMonsterChats` | getMyConfigMonsterChats |

### `content-meta-infos-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/users/ContentMetaInfosController/findDocumentReferenceViewByCode` | findDocumentReferenceViewByCode |
| GET | `/brain/api/users/ContentMetaInfosController/getContentMetaInfos` | getContentMetaInfos |
| GET | `/brain/api/users/ContentMetaInfosController/getContentObject` | getContentObject |
| POST | `/brain/api/users/ContentMetaInfosController/searchByDocumentName` | searchByDocumentName |
| POST | `/brain/api/users/ContentMetaInfosController/searchByDocumentNamePaged` | searchByDocumentNamePaged |

### `contents-acl-update-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/ContentsAclUpdateController/getContentsAclUpdateStatus` | getContentsAclUpdateStatus |
| POST | `/brain/api/admin/ContentsAclUpdateController/startContentsAclUpdate` | startContentsAclUpdate |
| POST | `/brain/api/admin/ContentsAclUpdateController/stopContentsAclUpdate` | stopContentsAclUpdate |
| POST | `/brain/api/admin/ContentsAclUpdateController/streamContentsAclUpdateProgress` | streamContentsAclUpdateProgress |

### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `data-flow-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/DataFlowMetaInfoController/getLocalDataFlow` | getLocalDataFlow |

### `decision-models-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/DecisionModelsController/getDecisionModelTypes` | getDecisionModelTypes |
| GET | `/brain/api/admin/DecisionModelsController/getRuntimeConfiguredDecisionModels` | getRuntimeConfiguredDecisionModels |

### `deepseek-chat-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/DeepseekChatModelsConfigurationController/deleteDeepseekChatModelConfig` | deleteDeepseekChatModelConfig |
| GET | `/brain/api/admin/DeepseekChatModelsConfigurationController/findDeepseekChatModelConfigByCode` | findDeepseekChatModelConfigByCode |
| POST | `/brain/api/admin/DeepseekChatModelsConfigurationController/getDeepseekModels` | getDeepseekChatModels |
| POST | `/brain/api/admin/DeepseekChatModelsConfigurationController/insertDeepseekChatModelConfig` | insertDeepseekChatModelConfig |
| POST | `/brain/api/admin/DeepseekChatModelsConfigurationController/updateDeepseekChatModelConfig` | updateDeepseekChatModelConfig |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/brain/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `embedding-models-controllers`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/EmbeddingModelsControllers/getEmbeddingModelTypes` | getEmbeddingModelTypes |
| GET | `/brain/api/admin/EmbeddingModelsControllers/getRuntimeConfiguredEmbeddingModels` | getRuntimeConfiguredEmbeddingModels |

### `functions-lookup-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/FunctionsLookupController/getAIToolsAndResourcesLibraryType` | getAIToolsAndResourcesLibraryType |
| GET | `/brain/api/admin/FunctionsLookupController/getAllFunctions` | getAllFunctions |
| GET | `/brain/api/admin/FunctionsLookupController/getAllFunctionsTree` | getAllFunctionsTree |
| GET | `/brain/api/admin/FunctionsLookupController/getAllLocalFunctions` | getAllLocalFunctions |
| GET | `/brain/api/admin/FunctionsLookupController/getAllLocalFunctionsTree` | getAllLocalFunctionsTree |
| GET | `/brain/api/admin/FunctionsLookupController/getToolSourceInfos` | getToolSourceInfos |

### `gebo-a-2-a-server-admin-controller`
| Method | Path | Operation |
|---|---|---|
| DELETE | `/brain/api/admin/GeboA2AServerAdminController/deleteA2AServer` | deleteA2AServer |
| GET | `/brain/api/admin/GeboA2AServerAdminController/findAll` | findAllA2AServer |
| GET | `/brain/api/admin/GeboA2AServerAdminController/findByCode` | findByCodeA2AServer |
| GET | `/brain/api/admin/GeboA2AServerAdminController/getExportKinds` | getExportKindsA2AServer |
| POST | `/brain/api/admin/GeboA2AServerAdminController/insertA2AServer` | insertA2AServer |
| POST | `/brain/api/admin/GeboA2AServerAdminController/updateA2AServer` | updateA2AServer |

### `gebo-admin-chat-pipelines-tooling-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/GeboAdminChatPipelinesToolingController/getPipelinesTooling` | getPipelinesTooling |
| POST | `/brain/api/admin/GeboAdminChatPipelinesToolingController/saveStepTooling` | saveStepTooling |

### `gebo-admin-chat-profiles-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GeboAdminChatProfilesConfigurationController/deleteChatProfile` | deleteChatProfile |
| GET | `/brain/api/admin/GeboAdminChatProfilesConfigurationController/findChatProfileConfigurationByCode` | findChatProfileConfigurationByCode |
| POST | `/brain/api/admin/GeboAdminChatProfilesConfigurationController/getAllChatProfileConfiguration` | getAllChatProfileConfiguration |
| POST | `/brain/api/admin/GeboAdminChatProfilesConfigurationController/getChatProfileConfigurationByQbe` | getChatProfileConfigurationByQbe |
| POST | `/brain/api/admin/GeboAdminChatProfilesConfigurationController/insertChatProfile` | insertChatProfile |
| POST | `/brain/api/admin/GeboAdminChatProfilesConfigurationController/updateChatProfile` | updateChatProfile |

### `gebo-admin-chat-rules-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GeboAdminChatRulesController/checkSharedRuleConflicts` | checkSharedRuleConflicts |
| POST | `/brain/api/admin/GeboAdminChatRulesController/createSharedRule` | createSharedRule |
| DELETE | `/brain/api/admin/GeboAdminChatRulesController/deleteSharedRule` | deleteSharedRule |
| GET | `/brain/api/admin/GeboAdminChatRulesController/getSharedRules` | getSharedRules |
| POST | `/brain/api/admin/GeboAdminChatRulesController/updateSharedRule` | updateSharedRule |

### `gebo-admin-prompt-use-info-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/GeboAdminPromptUseController/findAll` | findAllPromptUseInfo |
| GET | `/brain/api/admin/GeboAdminPromptUseController/findByCode` | findByCode |
| GET | `/brain/api/admin/GeboAdminPromptUseController/findByModule` | findByModule |

### `gebo-admin-prompts-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GeboAdminPromptsController/copyPromptConfig` | copyPromptConfig |
| POST | `/brain/api/admin/GeboAdminPromptsController/deletePromptConfig` | deletePromptConfig |
| GET | `/brain/api/admin/GeboAdminPromptsController/findGPromptUseInfoByUseCode` | findGPromptUseInfoByUseCode |
| GET | `/brain/api/admin/GeboAdminPromptsController/findPromptConfigByAgentId` | findPromptConfigByAgentId |
| GET | `/brain/api/admin/GeboAdminPromptsController/findPromptConfigByCode` | findPromptConfigByCode |
| GET | `/brain/api/admin/GeboAdminPromptsController/getAllPromptConfigsLightList` | getAllPromptConfigsLightList |
| GET | `/brain/api/admin/GeboAdminPromptsController/getAllowedPromptPlaceholders` | getAllowedPromptPlaceholders |
| GET | `/brain/api/admin/GeboAdminPromptsController/getKnownPromptPlaceholders` | getKnownPromptPlaceholders |
| GET | `/brain/api/admin/GeboAdminPromptsController/getPromptCategories` | getPromptCategories |
| POST | `/brain/api/admin/GeboAdminPromptsController/getPromptConfigByFilter` | getPromptConfigByFilter |
| POST | `/brain/api/admin/GeboAdminPromptsController/insertPromptConfig` | insertPromptConfig |
| GET | `/brain/api/admin/GeboAdminPromptsController/isPromptTemplateEditingEnabled` | isPromptTemplateEditingEnabled |
| POST | `/brain/api/admin/GeboAdminPromptsController/updatePromptConfig` | updatePromptConfig |

### `gebo-admin-rag-autotune-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/GeboAdminRagAutotuneController/getLatestComputedVectorStores` | getLatestComputedVectorStores |

### `gebo-agent-admin-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GeboAgentAdminController/checkAgentToolCollisions` | checkAgentToolCollisions |
| POST | `/brain/api/admin/GeboAgentAdminController/copyAgent` | copyAgent |
| DELETE | `/brain/api/admin/GeboAgentAdminController/deleteAgent` | deleteAgent |
| GET | `/brain/api/admin/GeboAgentAdminController/getAgentByCode` | getAgentByCode |
| GET | `/brain/api/admin/GeboAgentAdminController/getAgentRoles` | getAgentRoles |
| GET | `/brain/api/admin/GeboAgentAdminController/getAgents` | getAgents |
| GET | `/brain/api/admin/GeboAgentAdminController/getAgentsChoices` | getAgentsChoices |
| GET | `/brain/api/admin/GeboAgentAdminController/getPromptTemplateByAgentId` | getPromptTemplatesByAgentId |
| POST | `/brain/api/admin/GeboAgentAdminController/insertAgent` | insertAgent |
| POST | `/brain/api/admin/GeboAgentAdminController/updateAgent` | updateAgent |

### `gebo-agents-network-admin-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GeboAgentsNetworkAdminController/copyAgentsNetwork` | copyAgentsNetwork |
| POST | `/brain/api/admin/GeboAgentsNetworkAdminController/deleteAgentsNetwork` | deleteAgentsNetwork |
| GET | `/brain/api/admin/GeboAgentsNetworkAdminController/getAgentConfigs` | getAgentConfigs |
| GET | `/brain/api/admin/GeboAgentsNetworkAdminController/getAgentConfigsByServiceId` | getAgentConfigsByServiceId |
| GET | `/brain/api/admin/GeboAgentsNetworkAdminController/getAgentServices` | getAgentServices |
| GET | `/brain/api/admin/GeboAgentsNetworkAdminController/getAgentTypesCompatibility` | getAgentTypesCompatibility |
| POST | `/brain/api/admin/GeboAgentsNetworkAdminController/getAgentsMountedTools` | getAgentsMountedTools |
| GET | `/brain/api/admin/GeboAgentsNetworkAdminController/getAgentsNetwork` | getAgentsNetwork |
| GET | `/brain/api/admin/GeboAgentsNetworkAdminController/getAgentsNetworkByCode` | getAgentsNetworkByCode |
| GET | `/brain/api/admin/GeboAgentsNetworkAdminController/getCompatibleNextServices` | getCompatibleNextServices |
| GET | `/brain/api/admin/GeboAgentsNetworkAdminController/getCompatiblePreviousServices` | getCompatiblePreviousServices |
| GET | `/brain/api/admin/GeboAgentsNetworkAdminController/getNetworkAdapterServices` | getNetworkAdapterServices |
| GET | `/brain/api/admin/GeboAgentsNetworkAdminController/getNetworkServiceFactories` | getNetworkServiceFactories |
| POST | `/brain/api/admin/GeboAgentsNetworkAdminController/insertAgentsNetwork` | insertAgentsNetwork |
| POST | `/brain/api/admin/GeboAgentsNetworkAdminController/updateAgentsNetwork` | updateAgentsNetwork |
| POST | `/brain/api/admin/GeboAgentsNetworkAdminController/validateAgentsNetwork` | validateAgentsNetwork |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/brain/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/brain/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `gebo-chat-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/users/GeboDirectModelChatController/chat` | chat |
| GET | `/brain/api/users/GeboDirectModelChatController/getChatModelMetaInfos` | getChatModelMetaInfos |
| GET | `/brain/api/users/GeboDirectModelChatController/getChatModelUserInfo` | getChatModelUserInfo |
| GET | `/brain/api/users/GeboDirectModelChatController/getProviderCapabilities` | getProviderCapabilities |
| GET | `/brain/api/users/GeboDirectModelChatController/getVisibleKnowledgeBases` | getVisibleKnowledgeBases |
| POST | `/brain/api/users/GeboDirectModelChatController/streamResponse` | streamResponse |

### `gebo-chat-libraries-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/users/GeboChatLibrariesController/downloadChatLibraryResource` | downloadChatLibraryResource |
| GET | `/brain/api/users/GeboChatLibrariesController/getChatLibraryInstance` | getChatLibraryInstance |
| GET | `/brain/api/users/GeboChatLibrariesController/getChatWrittenFiles` | getChatWrittenFiles |

### `gebo-chat-pipelines-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/users/GeboChatPipelinesController/conversationOpening` | getConversationOpening |
| GET | `/brain/api/users/GeboChatPipelinesController/defaultPersonalPipelinesChatMenu` | getDefaultPersonalPipelinesChatMenu |
| POST | `/brain/api/users/GeboChatPipelinesController/executeChatPipeline` | executeChatPipeline |
| POST | `/brain/api/users/GeboChatPipelinesController/executeDefaultChatPipeline` | executeDefaultChatPipeline |
| POST | `/brain/api/users/GeboChatPipelinesController/executeDefaultRespawnAgenticChat` | executeDefaultRespawnAgenticChat |
| POST | `/brain/api/users/GeboChatPipelinesController/executeRespawnAgenticChat` | executeRespawnAgenticChat |
| POST | `/brain/api/users/GeboChatPipelinesController/generateConversationOpening` | generateConversationOpening |
| GET | `/brain/api/users/GeboChatPipelinesController/pendingNetworkOfAgentsSuspension` | pendingNetworkOfAgentsSuspension |
| GET | `/brain/api/users/GeboChatPipelinesController/personalPipelinesChatMenu` | getPersonalPipelinesChatMenu |
| GET | `/brain/api/users/GeboChatPipelinesController/stopChatPipeline` | stopChatPipeline |
| POST | `/brain/api/users/GeboChatPipelinesController/streamChatPipeline` | streamChatPipeline |
| POST | `/brain/api/users/GeboChatPipelinesController/streamDefaultChatPipeline` | streamDefaultChatPipeline |
| POST | `/brain/api/users/GeboChatPipelinesController/streamDefaultRespawnAgenticChat` | streamDefaultRespawnAgenticChat |
| POST | `/brain/api/users/GeboChatPipelinesController/streamRespawnAgenticChat` | streamRespawnAgenticChat |

### `gebo-chat-profile-lookup-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/users/GeboChatProfileLookupController/findChatProfileConfigurationLookupByCode` | findChatProfileConfigurationLookupByCode |
| POST | `/brain/api/users/GeboChatProfileLookupController/getAllChatProfileConfigurationLoookup` | getAllChatProfileConfigurationLoookup |
| POST | `/brain/api/users/GeboChatProfileLookupController/getChatProfileConfigurationLookupByQbe` | getChatProfileConfigurationLookupByQbe |

### `gebo-chat-rules-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/users/GeboChatRulesController/checkRuleConflicts` | checkRuleConflicts |
| POST | `/brain/api/users/GeboChatRulesController/createRule` | createRule |
| DELETE | `/brain/api/users/GeboChatRulesController/deleteRule` | deleteRule |
| GET | `/brain/api/users/GeboChatRulesController/getChatRules` | getChatRules |
| GET | `/brain/api/users/GeboChatRulesController/getMyRules` | getMyRules |
| GET | `/brain/api/users/GeboChatRulesController/getSharedRulesAppliedToMe` | getSharedRulesAppliedToMe |
| GET | `/brain/api/users/GeboChatRulesController/proposeRules` | proposeRules |
| POST | `/brain/api/users/GeboChatRulesController/updateRule` | updateRule |

### `gebo-deep-search-admin-controller`
| Method | Path | Operation |
|---|---|---|
| DELETE | `/brain/api/admin/GeboDeepSearchAdminController/deleteDeepSearchConfig` | deleteDeepSearchConfig |
| GET | `/brain/api/admin/GeboDeepSearchAdminController/getConfigurableDataSources` | getConfigurableDataSources |
| GET | `/brain/api/admin/GeboDeepSearchAdminController/getDeepSeachConfigs` | getDeepSeachConfigs |
| GET | `/brain/api/admin/GeboDeepSearchAdminController/getDeepSearchDefaultConfig` | getDeepSearchDefaultConfig |
| GET | `/brain/api/admin/GeboDeepSearchAdminController/getDeepSearchDefaultOrSystemConfig` | getDeepSearchDefaultOrSystemConfig |
| GET | `/brain/api/admin/GeboDeepSearchAdminController/getDeepSearchSystemConfig` | getDeepSearchSystemConfig |
| POST | `/brain/api/admin/GeboDeepSearchAdminController/insertDeepSearchConfig` | insertDeepSearchConfig |
| POST | `/brain/api/admin/GeboDeepSearchAdminController/updateDeepSearchConfig` | updateDeepSearchConfig |

### `gebo-deep-search-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/users/GeboDeepSearchController/getDeepSearchDataSources` | getDeepSearchDataSources |

### `gebo-fast-chat-profile-status-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/GeboFastChatProfileStatusController/getChatProfilesSetupStatus` | getChatProfilesSetupStatus |

### `gebo-fast-knowledge-base-setup-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/GeboFastKnowledgeBaseSetupController/getCompleteKnowledgeBaseSetupStatus` | getCompleteKnowledgeBaseSetupStatus |
| GET | `/brain/api/admin/GeboFastKnowledgeBaseSetupController/getContentProcessRows` | getContentProcessRows |

### `gebo-fast-llms-setup-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GeboFastLLMSSetupController/createLLMByAutoconfigure` | createLLMByAutoconfigure |
| POST | `/brain/api/admin/GeboFastLLMSSetupController/createLLMCredentials` | createLLMCredentials |
| POST | `/brain/api/admin/GeboFastLLMSSetupController/createLLMS` | createLLMS |
| GET | `/brain/api/admin/GeboFastLLMSSetupController/getActualLLMSConfiguration` | getActualLLMSConfiguration |
| GET | `/brain/api/admin/GeboFastLLMSSetupController/getLLMSSetupStatus` | getLLMSSetupStatus |
| POST | `/brain/api/admin/GeboFastLLMSSetupController/verifyCredentialsAndDownloadModels` | verifyCredentialsAndDownloadModels |
| POST | `/brain/api/admin/GeboFastLLMSSetupController/verifyVendorCredentialsAndDownloadModels` | verifyVendorCredentialsAndDownloadModels |

### `gebo-fast-vector-store-setup-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GeboFastVectorStoreSetupController/createVectorStoreConfiguration` | createVectorStoreConfiguration |
| GET | `/brain/api/admin/GeboFastVectorStoreSetupController/getVectorStoreStatus` | getVectorStoreStatus |

### `gebo-llm-generated-resource-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/users/GeboLLMGeneratedResourceController/serveLLMGeneratedContent/{userSessionCode}/{generatedResourceCode}` | serveLLMGeneratedContent |

### `gebo-mcp-server-admin-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GeboMCPServerAdminController/deleteMcpServer` | deleteMcpServer |
| GET | `/brain/api/admin/GeboMCPServerAdminController/findMcpServerByCode` | findMcpServerByCode |
| GET | `/brain/api/admin/GeboMCPServerAdminController/getAllMcpServers` | getAllMcpServers |
| POST | `/brain/api/admin/GeboMCPServerAdminController/getMcpServerPagedList` | getMcpServerPagedList |
| POST | `/brain/api/admin/GeboMCPServerAdminController/insertMcpServer` | insertMcpServer |
| POST | `/brain/api/admin/GeboMCPServerAdminController/setMcpServerAccessAcls` | setMcpServerAccessAcls |
| POST | `/brain/api/admin/GeboMCPServerAdminController/updateMcpServer` | updateMcpServer |

### `gebo-mcp-server-user-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/user/GeboMCPServerUserController/findAccessibleMcpServerByCode` | findAccessibleMcpServerByCode |
| GET | `/brain/api/user/GeboMCPServerUserController/getUsersCanAccessMcpServersList` | getUsersCanAccessMcpServersList |
| GET | `/brain/api/user/GeboMCPServerUserController/listAccessibleMcpServers` | listAccessibleMcpServers |

### `gebo-neo-4j-module-setup-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/GeboNeo4jModuleSetupController` | getNeo4jModuleSetupConfig |

### `gebo-rag-chat-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/users/GeboChatController/getChatModelUserInfoByChatProfileCode` | getChatModelUserInfoByChatProfileCode |
| GET | `/brain/api/users/GeboChatController/getChatProfileModelMetaInfos` | getChatProfileModelMetaInfos |
| GET | `/brain/api/users/GeboChatController/getProfileProviderModelCapabilities` | getProfileProviderModelCapabilities |
| GET | `/brain/api/users/GeboChatController/getVisibleKnowledgeBasesByProfileCode` | getVisibleKnowledgeBasesByProfileCode |
| GET | `/brain/api/users/GeboChatController/profiles` | getChatProfiles |
| POST | `/brain/api/users/GeboChatController/ragChat` | ragChat |
| POST | `/brain/api/users/GeboChatController/resolveForcedDocumentsRef` | resolveForcedDocumentsRef |
| POST | `/brain/api/users/GeboChatController/streamRagResponse` | streamRagResponse |

### `gebo-text-to-speech-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/users/GeboTextToSpeechController/isEnabled` | isEnabledTextToSpeech |
| POST | `/brain/api/users/GeboTextToSpeechController/speechText` | speechText |

### `gebo-transcript-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/users/GeboTranscriptController/isEnabled` | isEnabledTranscript |
| POST | `/brain/api/users/GeboTranscriptController/transcriptText` | transcriptText |

### `gebo-user-chat-uploads-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/users/GeboUserChatUploadsController/acceptedFileTypes` | acceptedFileTypes |
| POST | `/brain/api/users/GeboUserChatUploadsController/chatSessionCreateWithUpload/{chatModelCode}` | chatSessionCreateWithUpload |
| POST | `/brain/api/users/GeboUserChatUploadsController/chatSessionUpload/{userSessionCode}` | chatSessionUpload |
| DELETE | `/brain/api/users/GeboUserChatUploadsController/deleteSessionUploads/{userSessionCode}` | deleteSessionUploads |
| POST | `/brain/api/users/GeboUserChatUploadsController/ragChatSessionCreateWithUpload/{chatProfileCode}` | ragChatSessionCreateWithUpload |
| GET | `/brain/api/users/GeboUserChatUploadsController/serveContent/{userSessionCode}/{uploadedContentId}` | serveContent |

### `gebo-user-chats-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/users/GeboUserChatsController/branchChat` | branchChat |
| POST | `/brain/api/users/GeboUserChatsController/changeChatDescription` | changeChatDescription |
| GET | `/brain/api/users/GeboUserChatsController/createCleanChatByChatProfileCode` | createCleanChatByChatProfileCode |
| GET | `/brain/api/users/GeboUserChatsController/createCleanChatByDefaultModel` | createCleanChatByDefaultModel |
| GET | `/brain/api/users/GeboUserChatsController/createCleanChatByModelCode` | createCleanChatByModelCode |
| DELETE | `/brain/api/users/GeboUserChatsController/deleteChat` | deleteChat |
| GET | `/brain/api/users/GeboUserChatsController/exportResponse2file` | exportResponse2file |
| GET | `/brain/api/users/GeboUserChatsController/getAnswerFeedbacks` | getAnswerFeedbacks |
| GET | `/brain/api/users/GeboUserChatsController/getChatHistory` | getChatHistory |
| GET | `/brain/api/users/GeboUserChatsController/getChatInfosByCode` | getChatInfosByCode |
| POST | `/brain/api/users/GeboUserChatsController/getChatInfosByQbe` | getChatInfosByQbe |
| GET | `/brain/api/users/GeboUserChatsController/getMyChats` | getMyChats |
| GET | `/brain/api/users/GeboUserChatsController/getMyChatsByContextCode` | getMyChatsByContextCode |
| GET | `/brain/api/users/GeboUserChatsController/getMyChatsPaged` | getMyChatsPaged |
| GET | `/brain/api/users/GeboUserChatsController/getUIConfig` | getUIConfig |
| GET | `/brain/api/users/GeboUserChatsController/isMinimalLLMSSetupDone` | isMinimalLLMSSetupDone |
| DELETE | `/brain/api/users/GeboUserChatsController/removeAnswerFeedback` | removeAnswerFeedback |
| GET | `/brain/api/users/GeboUserChatsController/searchMyChats` | searchMyChats |
| POST | `/brain/api/users/GeboUserChatsController/setAnswerFeedback` | setAnswerFeedback |
| GET | `/brain/api/users/GeboUserChatsController/suggestChatDescription` | suggestChatDescription |

### `gebo-user-knowledge-base-semantic-search-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/users/GeboUserKnowledgeBaseSemanticSearchController/semanticSearch` | semanticSearch |

### `generic-open-ai-decision-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GenericOpenAIDecisionModelsConfigurationController/deleteGenericOpenAIAPIDecisionModelConfig` | deleteGenericOpenAIAPIDecisionModelConfig |
| GET | `/brain/api/admin/GenericOpenAIDecisionModelsConfigurationController/findGenericOpenAIAPIDecisionModelConfigByCode` | findGenericOpenAIAPIDecisionModelConfigByCode |
| POST | `/brain/api/admin/GenericOpenAIDecisionModelsConfigurationController/getGenericOpenAIAPIDecisionModels` | getGenericOpenAIAPIDecisionModels |
| GET | `/brain/api/admin/GenericOpenAIDecisionModelsConfigurationController/getGenericOpenAIDecisionModelConfigs` | getGenericOpenAIDecisionModelConfigs |
| GET | `/brain/api/admin/GenericOpenAIDecisionModelsConfigurationController/getGenericOpenAIDecisionModelTypes` | getGenericOpenAIDecisionModelTypes |
| POST | `/brain/api/admin/GenericOpenAIDecisionModelsConfigurationController/insertGenericOpenAIAPIDecisionModelConfig` | insertGenericOpenAIAPIDecisionModelConfig |
| POST | `/brain/api/admin/GenericOpenAIDecisionModelsConfigurationController/updateGenericOpenAIAPIDecisionModelConfig` | updateGenericOpenAIAPIDecisionModelConfig |

### `generic-open-ai-ranker-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GenerigOpenAIRankerModelsConfigurationController/deleteGenericOpenAIAPIRankerModelConfig` | deleteGenericOpenAIAPIRankerModelConfig |
| GET | `/brain/api/admin/GenerigOpenAIRankerModelsConfigurationController/findGenericOpenAIAPIRankerModelConfigByCode` | findGenericOpenAIAPIRankerModelConfigByCode |
| POST | `/brain/api/admin/GenerigOpenAIRankerModelsConfigurationController/getGenericOpenAIAPIRankerModels` | getGenericOpenAIAPIRankerModels |
| GET | `/brain/api/admin/GenerigOpenAIRankerModelsConfigurationController/getGenericOpenAIRankerModelConfigs` | getGenericOpenAIRankerModelConfigs |
| GET | `/brain/api/admin/GenerigOpenAIRankerModelsConfigurationController/getGenericOpenAIRankerModelTypes` | getGenericOpenAIRankerModelTypes |
| POST | `/brain/api/admin/GenerigOpenAIRankerModelsConfigurationController/insertGenericOpenAIAPIRankerModelConfig` | insertGenericOpenAIAPIRankerModelConfig |
| POST | `/brain/api/admin/GenerigOpenAIRankerModelsConfigurationController/updateGenericOpenAIAPIRankerModelConfig` | updateGenericOpenAIAPIRankerModelConfig |

### `generic-open-aiapi-chat-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GenericOpenAIAPIChatModelsConfigurationController/deleteGenericOpenAIAPIChatModelConfig` | deleteGenericOpenAIAPIChatModelConfig |
| GET | `/brain/api/admin/GenericOpenAIAPIChatModelsConfigurationController/findGenericOpenAIAPIChatModelConfigByCode` | findGenericOpenAIAPIChatModelConfigByCode |
| POST | `/brain/api/admin/GenericOpenAIAPIChatModelsConfigurationController/getGenericOpenAIAPIChatModels` | getGenericOpenAIAPIChatModels |
| GET | `/brain/api/admin/GenericOpenAIAPIChatModelsConfigurationController/getGenericOpenAIChatModelTypes` | getGenericOpenAIChatModelTypes |
| POST | `/brain/api/admin/GenericOpenAIAPIChatModelsConfigurationController/insertGenericOpenAIAPIChatModelConfig` | insertGenericOpenAIAPIChatModelConfig |
| POST | `/brain/api/admin/GenericOpenAIAPIChatModelsConfigurationController/updateGenericOpenAIAPIChatModelConfig` | updateGenericOpenAIAPIChatModelConfig |

### `generic-open-aiapi-embedding-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GenericOpenAIAPIEmbeddingModelsConfigurationController/deleteGenericOpenAIAPIEmbeddingModelConfig` | deleteGenericOpenAIAPIEmbeddingModelConfig |
| GET | `/brain/api/admin/GenericOpenAIAPIEmbeddingModelsConfigurationController/findGenericOpenAIAPIEmbeddingModelConfigByCode` | findGenericOpenAIAPIEmbeddingModelConfigByCode |
| POST | `/brain/api/admin/GenericOpenAIAPIEmbeddingModelsConfigurationController/getGenericOpenAIAPIEmbeddingModels` | getGenericOpenAIAPIEmbeddingModels |
| GET | `/brain/api/admin/GenericOpenAIAPIEmbeddingModelsConfigurationController/getGenericOpenAIEmbeddingModelTypes` | getGenericOpenAIEmbeddingModelTypes |
| POST | `/brain/api/admin/GenericOpenAIAPIEmbeddingModelsConfigurationController/insertGenericOpenAIAPIEmbeddingModelConfig` | insertGenericOpenAIAPIEmbeddingModelConfig |
| POST | `/brain/api/admin/GenericOpenAIAPIEmbeddingModelsConfigurationController/updateGenericOpenAIAPIEmbeddingModelConfig` | updateGenericOpenAIAPIEmbeddingModelConfig |

### `generic-open-aiapi-image-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GenericOpenAIAPIImageModelsConfigurationController/deleteGenericOpenAIAPIImageModelConfig` | deleteGenericOpenAIAPIImageModelConfig |
| GET | `/brain/api/admin/GenericOpenAIAPIImageModelsConfigurationController/findGenericOpenAIAPIImageModelConfigByCode` | findGenericOpenAIAPIImageModelConfigByCode |
| POST | `/brain/api/admin/GenericOpenAIAPIImageModelsConfigurationController/getGenericOpenAIAPIImageModels` | getGenericOpenAIAPIImageModels |
| GET | `/brain/api/admin/GenericOpenAIAPIImageModelsConfigurationController/getGenericOpenAIImageModelConfigs` | getGenericOpenAIImageModelConfigs |
| GET | `/brain/api/admin/GenericOpenAIAPIImageModelsConfigurationController/getGenericOpenAIImageModelTypes` | getGenericOpenAIImageModelTypes |
| POST | `/brain/api/admin/GenericOpenAIAPIImageModelsConfigurationController/insertGenericOpenAIAPIImageModelConfig` | insertGenericOpenAIAPIImageModelConfig |
| POST | `/brain/api/admin/GenericOpenAIAPIImageModelsConfigurationController/updateGenericOpenAIAPIImageModelConfig` | updateGenericOpenAIAPIImageModelConfig |

### `generic-open-aiapi-text-to-speech-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GenericOpenAIAPITextToSpeechModelsConfigurationController/deleteGenericOpenAIAPITextToSpeechModelConfig` | deleteGenericOpenAIAPITextToSpeechModelConfig |
| GET | `/brain/api/admin/GenericOpenAIAPITextToSpeechModelsConfigurationController/findGenericOpenAIAPITextToSpeechModelConfigByCode` | findGenericOpenAIAPITextToSpeechModelConfigByCode |
| POST | `/brain/api/admin/GenericOpenAIAPITextToSpeechModelsConfigurationController/getGenericOpenAIAPITextToSpeechModels` | getGenericOpenAIAPITextToSpeechModels |
| GET | `/brain/api/admin/GenericOpenAIAPITextToSpeechModelsConfigurationController/getGenericOpenAITextToSpeechModelConfigs` | getGenericOpenAITextToSpeechModelConfigs |
| GET | `/brain/api/admin/GenericOpenAIAPITextToSpeechModelsConfigurationController/getGenericOpenAITextToSpeechModelTypes` | getGenericOpenAITextToSpeechModelTypes |
| POST | `/brain/api/admin/GenericOpenAIAPITextToSpeechModelsConfigurationController/insertGenericOpenAIAPITextToSpeechModelConfig` | insertGenericOpenAIAPITextToSpeechModelConfig |
| POST | `/brain/api/admin/GenericOpenAIAPITextToSpeechModelsConfigurationController/updateGenericOpenAIAPITextToSpeechModelConfig` | updateGenericOpenAIAPITextToSpeechModelConfig |

### `generic-open-aiapi-transcript-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GenericOpenAIAPITranscriptModelsConfigurationController/deleteGenericOpenAIAPITranscriptModelConfig` | deleteGenericOpenAIAPITranscriptModelConfig |
| GET | `/brain/api/admin/GenericOpenAIAPITranscriptModelsConfigurationController/findGenericOpenAIAPITranscriptModelConfigByCode` | findGenericOpenAIAPITranscriptModelConfigByCode |
| POST | `/brain/api/admin/GenericOpenAIAPITranscriptModelsConfigurationController/getGenericOpenAIAPITranscriptModels` | getGenericOpenAIAPITranscriptModels |
| GET | `/brain/api/admin/GenericOpenAIAPITranscriptModelsConfigurationController/getGenericOpenAITranscriptModelConfigs` | getGenericOpenAITranscriptModelConfigs |
| GET | `/brain/api/admin/GenericOpenAIAPITranscriptModelsConfigurationController/getGenericOpenAITranscriptModelTypes` | getGenericOpenAITranscriptModelTypes |
| POST | `/brain/api/admin/GenericOpenAIAPITranscriptModelsConfigurationController/insertGenericOpenAIAPITranscriptModelConfig` | insertGenericOpenAIAPITranscriptModelConfig |
| POST | `/brain/api/admin/GenericOpenAIAPITranscriptModelsConfigurationController/updateGenericOpenAIAPITranscriptModelConfig` | updateGenericOpenAIAPITranscriptModelConfig |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `google-search-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GoogleSearchConfigurationController/deleteGGoogleSearchApiCredentials` | deleteGGoogleSearchApiCredentials |
| POST | `/brain/api/admin/GoogleSearchConfigurationController/fastInsertGoogleSearchApiCredentials` | fastInsertGoogleSearchApiCredentials |
| GET | `/brain/api/admin/GoogleSearchConfigurationController/getGoogleSearchApiCredentials` | getGoogleSearchApiCredentials |
| GET | `/brain/api/admin/GoogleSearchConfigurationController/getGoogleSearchStatus` | getGoogleSearchStatus |
| POST | `/brain/api/admin/GoogleSearchConfigurationController/insertGGoogleSearchApiCredentials` | insertGGoogleSearchApiCredentials |
| GET | `/brain/api/admin/GoogleSearchConfigurationController/searchGGoogleSearchApiCredentialsByCode` | searchGGoogleSearchApiCredentialsByCode |
| POST | `/brain/api/admin/GoogleSearchConfigurationController/updateGGoogleSearchApiCredentials` | updateGGoogleSearchApiCredentials |

### `google-search-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/users/GoogleSearchController/googleSearch` | googleSearch |

### `google-vertex-chat-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GoogleVertexModelsConfigurationController/deleteGoogleVertexChatModelConfig` | deleteGoogleVertexChatModelConfig |
| GET | `/brain/api/admin/GoogleVertexModelsConfigurationController/findGoogleVertexChatModelConfigByCode` | findGoogleVertexChatModelConfigByCode |
| POST | `/brain/api/admin/GoogleVertexModelsConfigurationController/getGoogleVertexChatModels` | getGoogleVertexChatModels |
| POST | `/brain/api/admin/GoogleVertexModelsConfigurationController/insertGoogleVertexChatModelConfig` | insertGoogleVertexChatModelConfig |
| POST | `/brain/api/admin/GoogleVertexModelsConfigurationController/updateGoogleVertexChatModelConfig` | updateGoogleVertexChatModelConfig |

### `google-vertex-embedding-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/GoogleVertexEmbeddingModelsConfigurationController/deleteGoogleVertexEmbeddingModelConfig` | deleteGoogleVertexEmbeddingModelConfig |
| GET | `/brain/api/admin/GoogleVertexEmbeddingModelsConfigurationController/findGoogleVertexEmbeddingModelConfigByCode` | findGoogleVertexEmbeddingModelConfigByCode |
| POST | `/brain/api/admin/GoogleVertexEmbeddingModelsConfigurationController/getGoogleVertexEmbeddingModels` | getGoogleVertexEmbeddingModels |
| POST | `/brain/api/admin/GoogleVertexEmbeddingModelsConfigurationController/insertGoogleVertexEmbeddingModelConfig` | insertGoogleVertexEmbeddingModelConfig |
| POST | `/brain/api/admin/GoogleVertexEmbeddingModelsConfigurationController/updateGoogleVertexEmbeddingModelConfig` | updateGoogleVertexEmbeddingModelConfig |

### `human-in-the-loop-requests-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/users/HumanInTheLoopRequestsController/answer` | answer |
| GET | `/brain/api/users/HumanInTheLoopRequestsController/humanInTheLoopRequest` | humanInTheLoopRequest |

### `image-models-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/ImageModelsController/getImageModelTypes` | getImageModelTypes |
| GET | `/brain/api/admin/ImageModelsController/getRuntimeConfiguredImageModels` | getRuntimeConfiguredImageModels |

### `ingestion-file-types-library-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/users/IngestionFileTypesLibraryController/getAllFileTypes` | getAllFileTypes |
| GET | `/brain/api/users/IngestionFileTypesLibraryController/getIngestionFileTypeByExtension` | getIngestionFileTypeByExtension |
| GET | `/brain/api/users/IngestionFileTypesLibraryController/getIngestionReadingModules` | getIngestionReadingModules |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `jinfer-chat-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/JinferChatModelsConfigurationController/deleteJinferChatModelConfig` | deleteJinferChatModelConfig |
| GET | `/brain/api/admin/JinferChatModelsConfigurationController/findJinferChatModelConfigByCode` | findJinferChatModelConfigByCode |
| POST | `/brain/api/admin/JinferChatModelsConfigurationController/getJinferChatModels` | getJinferChatModels |
| POST | `/brain/api/admin/JinferChatModelsConfigurationController/insertJinferChatModelConfig` | insertJinferChatModelConfig |
| POST | `/brain/api/admin/JinferChatModelsConfigurationController/updateJinferChatModelConfig` | updateJinferChatModelConfig |

### `jinfer-decision-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/JinferDecisionModelsConfigurationController/deleteJinferDecisionModelConfig` | deleteJinferDecisionModelConfig |
| GET | `/brain/api/admin/JinferDecisionModelsConfigurationController/findJinferDecisionModelConfigByCode` | findJinferDecisionModelConfigByCode |
| POST | `/brain/api/admin/JinferDecisionModelsConfigurationController/getJinferDecisionModels` | getJinferDecisionModels |
| POST | `/brain/api/admin/JinferDecisionModelsConfigurationController/insertJinferDecisionModelConfig` | insertJinferDecisionModelConfig |
| POST | `/brain/api/admin/JinferDecisionModelsConfigurationController/updateJinferDecisionModelConfig` | updateJinferDecisionModelConfig |

### `jinfer-embedding-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/JinferEmbeddingModelsConfigurationController/deleteJinferEmbeddingModelConfig` | deleteJinferEmbeddingModelConfig |
| GET | `/brain/api/admin/JinferEmbeddingModelsConfigurationController/findJinferEmbeddingModelConfigByCode` | findJinferEmbeddingModelConfigByCode |
| POST | `/brain/api/admin/JinferEmbeddingModelsConfigurationController/getJinferEmbeddingModels` | getJinferEmbeddingModels |
| POST | `/brain/api/admin/JinferEmbeddingModelsConfigurationController/insertJinferEmbeddingModelConfig` | insertJinferEmbeddingModelConfig |
| POST | `/brain/api/admin/JinferEmbeddingModelsConfigurationController/updateJinferEmbeddingModelConfig` | updateJinferEmbeddingModelConfig |

### `jinfer-models-hub-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/JinferModelsHubController/describeJinferModel` | describeJinferModel |
| POST | `/brain/api/admin/JinferModelsHubController/describeJinferModelCompanions` | describeJinferModelCompanions |
| GET | `/brain/api/admin/JinferModelsHubController/getJinferCachedModels` | getJinferCachedModels |
| GET | `/brain/api/admin/JinferModelsHubController/getJinferCatalogModels` | getJinferCatalogModels |
| GET | `/brain/api/admin/JinferModelsHubController/getJinferDownloadStatus` | getJinferDownloadStatus |
| GET | `/brain/api/admin/JinferModelsHubController/getJinferDownloads` | getJinferDownloads |
| GET | `/brain/api/admin/JinferModelsHubController/getJinferRepositoryFiles` | getJinferRepositoryFiles |
| GET | `/brain/api/admin/JinferModelsHubController/getJinferRuntimeInfo` | getJinferRuntimeInfo |
| POST | `/brain/api/admin/JinferModelsHubController/removeJinferCachedModel` | removeJinferCachedModel |
| GET | `/brain/api/admin/JinferModelsHubController/searchJinferHubModels` | searchJinferHubModels |
| POST | `/brain/api/admin/JinferModelsHubController/startJinferDownload` | startJinferDownload |

### `jinfer-ranker-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/JinferRankerModelsConfigurationController/deleteJinferRankerModelConfig` | deleteJinferRankerModelConfig |
| GET | `/brain/api/admin/JinferRankerModelsConfigurationController/findJinferRankerModelConfigByCode` | findJinferRankerModelConfigByCode |
| POST | `/brain/api/admin/JinferRankerModelsConfigurationController/getJinferRankerModels` | getJinferRankerModels |
| POST | `/brain/api/admin/JinferRankerModelsConfigurationController/insertJinferRankerModelConfig` | insertJinferRankerModelConfig |
| POST | `/brain/api/admin/JinferRankerModelsConfigurationController/updateJinferRankerModelConfig` | updateJinferRankerModelConfig |

### `jinfer-text-to-speech-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/JinferTextToSpeechModelsConfigurationController/deleteJinferTextToSpeechModelConfig` | deleteJinferTextToSpeechModelConfig |
| GET | `/brain/api/admin/JinferTextToSpeechModelsConfigurationController/findJinferTextToSpeechModelConfigByCode` | findJinferTextToSpeechModelConfigByCode |
| POST | `/brain/api/admin/JinferTextToSpeechModelsConfigurationController/getJinferTextToSpeechModels` | getJinferTextToSpeechModels |
| POST | `/brain/api/admin/JinferTextToSpeechModelsConfigurationController/insertJinferTextToSpeechModelConfig` | insertJinferTextToSpeechModelConfig |
| POST | `/brain/api/admin/JinferTextToSpeechModelsConfigurationController/updateJinferTextToSpeechModelConfig` | updateJinferTextToSpeechModelConfig |

### `jinfer-transcript-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/JinferTranscriptModelsConfigurationController/deleteJinferTranscriptModelConfig` | deleteJinferTranscriptModelConfig |
| GET | `/brain/api/admin/JinferTranscriptModelsConfigurationController/findJinferTranscriptModelConfigByCode` | findJinferTranscriptModelConfigByCode |
| POST | `/brain/api/admin/JinferTranscriptModelsConfigurationController/getJinferTranscriptModels` | getJinferTranscriptModels |
| POST | `/brain/api/admin/JinferTranscriptModelsConfigurationController/insertJinferTranscriptModelConfig` | insertJinferTranscriptModelConfig |
| POST | `/brain/api/admin/JinferTranscriptModelsConfigurationController/updateJinferTranscriptModelConfig` | updateJinferTranscriptModelConfig |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/brain/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/brain/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |

### `knowledge-base-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/KnowledgeBaseController/deleteKnowledgeBase` | deleteKnowledgeBase |
| GET | `/brain/api/admin/KnowledgeBaseController/findKnowledgeBaseByCode` | findKnowledgeBaseByCode |
| POST | `/brain/api/admin/KnowledgeBaseController/findKnowledgeBasesByQbe` | findKnowledgeBasesByQbe |
| GET | `/brain/api/admin/KnowledgeBaseController/getChildKnowledgeBases` | getChildKnowledgeBases |
| GET | `/brain/api/admin/KnowledgeBaseController/getKnowledgeBases` | getKnowledgeBases |
| POST | `/brain/api/admin/KnowledgeBaseController/insertKnowledgeBase` | insertKnowledgeBase |
| POST | `/brain/api/admin/KnowledgeBaseController/updateKnowledgeBase` | updateKnowledgeBase |

### `language-resources-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/users/LanguageResourcesController` | getAllResourcesByLanguage |
| GET | `/brain/api/users/LanguageResourcesController/getUIComponentLabels` | getUIComponentLabels |
| POST | `/brain/api/users/LanguageResourcesController/update` | update |

### `log-view-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/LogViewController/deleteJobStatus` | deleteJobStatus |
| POST | `/brain/api/admin/LogViewController/getJobMessagesPaged` | getJobMessagesPaged |
| POST | `/brain/api/admin/LogViewController/getJobsEntries` | getJobsEntries |
| POST | `/brain/api/admin/LogViewController/getJobsEntriesForClassName` | getJobsEntriesForClassName |
| POST | `/brain/api/admin/LogViewController/getJobsEntriesForJobType` | getJobsEntriesForJobType |
| POST | `/brain/api/admin/LogViewController/getJobsEntriesForProjectEndpoint` | getJobsEntriesForProjectEndpointLogView |

### `mcp-client-config-controller`
| Method | Path | Operation |
|---|---|---|
| DELETE | `/brain/api/admin/McpClientConfigController/deleteMCPClientConfig` | deleteMCPClientConfig |
| GET | `/brain/api/admin/McpClientConfigController/findMCPClientConfigByCode` | findMCPClientConfigByCode |
| POST | `/brain/api/admin/McpClientConfigController/findMCPClientConfigByQbe` | findMCPClientConfigByQbe |
| GET | `/brain/api/admin/McpClientConfigController/getDefaultRequestTimeoutSeconds` | getDefaultRequestTimeoutSeconds |
| POST | `/brain/api/admin/McpClientConfigController/insertMCPClientConfig` | insertMCPClientConfig |
| POST | `/brain/api/admin/McpClientConfigController/listMCPClientConfig` | listMCPClientConfig |
| POST | `/brain/api/admin/McpClientConfigController/testAndDiscovery` | testAndDiscovery |
| POST | `/brain/api/admin/McpClientConfigController/updateMCPClientConfig` | updateMCPClientConfig |

### `mistral-ai-chat-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/MistralAIChatModelsConfigurationController/deleteMistralAIChatModelConfig` | deleteMistralAIChatModelConfig |
| GET | `/brain/api/admin/MistralAIChatModelsConfigurationController/findMistralAIChatModelConfigByCode` | findMistralAIChatModelConfigByCode |
| POST | `/brain/api/admin/MistralAIChatModelsConfigurationController/getMistralAIChatModels` | getMistralAIChatModels |
| POST | `/brain/api/admin/MistralAIChatModelsConfigurationController/insertMistralAIChatModelConfig` | insertMistralAIChatModelConfig |
| POST | `/brain/api/admin/MistralAIChatModelsConfigurationController/updateMistralAIChatModelConfig` | updateMistralAIChatModelConfig |

### `mistral-ai-embedding-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/MistralAIEmbeddingModelsConfigurationController/deleteMistralAIEmbeddingModelConfig` | deleteMistralAIEmbeddingModelConfig |
| GET | `/brain/api/admin/MistralAIEmbeddingModelsConfigurationController/findMistralAIEmbeddingModelConfigByCode` | findMistralAIEmbeddingModelConfigByCode |
| POST | `/brain/api/admin/MistralAIEmbeddingModelsConfigurationController/getMistralAIEmbeddingModels` | getMistralAIEmbeddingModels |
| POST | `/brain/api/admin/MistralAIEmbeddingModelsConfigurationController/insertMistralAIEmbeddingModelConfig` | insertMistralAIEmbeddingModelConfig |
| POST | `/brain/api/admin/MistralAIEmbeddingModelsConfigurationController/updateMistralAIEmbeddingModelConfig` | updateMistralAIEmbeddingModelConfig |

### `nestdaddy-search-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/NestdaddySearchConfigurationController/deleteGNestdaddySearchApiCredentials` | deleteGNestdaddySearchApiCredentials |
| POST | `/brain/api/admin/NestdaddySearchConfigurationController/fastInsertNestdaddySearchApiCredentials` | fastInsertNestdaddySearchApiCredentials |
| GET | `/brain/api/admin/NestdaddySearchConfigurationController/getNestdaddySearchApiCredentials` | getNestdaddySearchApiCredentials |
| GET | `/brain/api/admin/NestdaddySearchConfigurationController/getNestdaddySearchStatus` | getNestdaddySearchStatus |
| POST | `/brain/api/admin/NestdaddySearchConfigurationController/insertGNestdaddySearchApiCredentials` | insertGNestdaddySearchApiCredentials |
| GET | `/brain/api/admin/NestdaddySearchConfigurationController/searchGNestdaddySearchApiCredentialsByCode` | searchGNestdaddySearchApiCredentialsByCode |
| POST | `/brain/api/admin/NestdaddySearchConfigurationController/updateGNestdaddySearchApiCredentials` | updateGNestdaddySearchApiCredentials |

### `network-of-agents-condition-events-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/users/NetworkOfAgentsConditionEventsController/conditionEventStatus` | conditionEventStatus |
| POST | `/brain/api/users/NetworkOfAgentsConditionEventsController/deliverConditionEvent` | deliverConditionEvent |

### `ollama-chat-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/OllamaChatModelsConfigurationController/deleteOllamaChatModelConfig` | deleteOllamaChatModelConfig |
| GET | `/brain/api/admin/OllamaChatModelsConfigurationController/findOllamaChatModelConfigByCode` | findOllamaChatModelConfigByCode |
| POST | `/brain/api/admin/OllamaChatModelsConfigurationController/getOllamaModels` | getOllamaChatModels |
| POST | `/brain/api/admin/OllamaChatModelsConfigurationController/insertOllamaChatModelConfig` | insertOllamaChatModelConfig |
| POST | `/brain/api/admin/OllamaChatModelsConfigurationController/updateOllamaChatModelConfig` | updateOllamaChatModelConfig |

### `ollama-decision-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/OllamaDecisionModelsConfigurationController/deleteOllamaDecisionModelConfig` | deleteOllamaDecisionModelConfig |
| GET | `/brain/api/admin/OllamaDecisionModelsConfigurationController/findOllamaDecisionModelConfigByCode` | findOllamaDecisionModelConfigByCode |
| POST | `/brain/api/admin/OllamaDecisionModelsConfigurationController/getOllamaDecisionModels` | getOllamaDecisionModels |
| POST | `/brain/api/admin/OllamaDecisionModelsConfigurationController/insertOllamaDecisionModelConfig` | insertOllamaDecisionModelConfig |
| POST | `/brain/api/admin/OllamaDecisionModelsConfigurationController/updateOllamaDecisionModelConfig` | updateOllamaDecisionModelConfig |

### `ollama-embedding-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/OllamaEmbeddingModelsConfigurationController/deleteOllamaEmbeddingModelConfig` | deleteOllamaEmbeddingModelConfig |
| GET | `/brain/api/admin/OllamaEmbeddingModelsConfigurationController/findOllamaEmbeddingModelConfigByCode` | findOllamaEmbeddingModelConfigByCode |
| POST | `/brain/api/admin/OllamaEmbeddingModelsConfigurationController/getOllamaEmbeddingModels` | getOllamaEmbeddingModels |
| POST | `/brain/api/admin/OllamaEmbeddingModelsConfigurationController/insertOllamaEmbeddingModelConfig` | insertOllamaEmbeddingModelConfig |
| POST | `/brain/api/admin/OllamaEmbeddingModelsConfigurationController/updateOllamaEmbeddingModelConfig` | updateOllamaEmbeddingModelConfig |

### `onnx-transformers-embedding-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/ONNXTransformersEmbeddingModelsConfigurationController/deleteONNXTransformersEmbeddingModelConfig` | deleteONNXTransformersEmbeddingModelConfig |
| GET | `/brain/api/admin/ONNXTransformersEmbeddingModelsConfigurationController/findONNXTransformersEmbeddingModelConfigByCode` | findONNXTransformersEmbeddingModelConfigByCode |
| POST | `/brain/api/admin/ONNXTransformersEmbeddingModelsConfigurationController/getONNXTransformersEmbeddingModels` | getONNXTransformersEmbeddingModels |
| POST | `/brain/api/admin/ONNXTransformersEmbeddingModelsConfigurationController/insertONNXTransformersEmbeddingModelConfig` | insertONNXTransformersEmbeddingModelConfig |
| POST | `/brain/api/admin/ONNXTransformersEmbeddingModelsConfigurationController/updateONNXTransformersEmbeddingModelConfig` | updateONNXTransformersEmbeddingModelConfig |

### `open-ai-chat-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/OpenAIModelsConfigurationController/deleteOpenAIChatModelConfig` | deleteOpenAIChatModelConfig |
| GET | `/brain/api/admin/OpenAIModelsConfigurationController/findOpenAIChatModelConfigByCode` | findOpenAIChatModelConfigByCode |
| POST | `/brain/api/admin/OpenAIModelsConfigurationController/getOpenAIChatModels` | getOpenAIChatModels |
| POST | `/brain/api/admin/OpenAIModelsConfigurationController/insertOpenAIChatModelConfig` | insertOpenAIChatModelConfig |
| POST | `/brain/api/admin/OpenAIModelsConfigurationController/updateOpenAIChatModelConfig` | updateOpenAIChatModelConfig |

### `open-ai-decision-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/OpenAIDecisionModelsConfigurationController/deleteOpenAIDecisionModelConfig` | deleteOpenAIDecisionModelConfig |
| GET | `/brain/api/admin/OpenAIDecisionModelsConfigurationController/findOpenAIDecisionModelConfigByCode` | findOpenAIDecisionModelConfigByCode |
| POST | `/brain/api/admin/OpenAIDecisionModelsConfigurationController/getOpenAIDecisionModels` | getOpenAIDecisionModels |
| POST | `/brain/api/admin/OpenAIDecisionModelsConfigurationController/insertOpenAIDecisionModelConfig` | insertOpenAIDecisionModelConfig |
| POST | `/brain/api/admin/OpenAIDecisionModelsConfigurationController/updateOpenAIDecisionModelConfig` | updateOpenAIDecisionModelConfig |

### `open-ai-embedding-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/OpenAIEmbeddingModelsConfigurationController/deleteOpenAIEmbeddingModelConfig` | deleteOpenAIEmbeddingModelConfig |
| GET | `/brain/api/admin/OpenAIEmbeddingModelsConfigurationController/findOpenAIEmbeddingModelConfigByCode` | findOpenAIEmbeddingModelConfigByCode |
| POST | `/brain/api/admin/OpenAIEmbeddingModelsConfigurationController/getOpenAIEmbeddingModels` | getOpenAIEmbeddingModels |
| POST | `/brain/api/admin/OpenAIEmbeddingModelsConfigurationController/insertOpenAIEmbeddingModelConfig` | insertOpenAIEmbeddingModelConfig |
| POST | `/brain/api/admin/OpenAIEmbeddingModelsConfigurationController/updateOpenAIEmbeddingModelConfig` | updateOpenAIEmbeddingModelConfig |

### `open-ai-image-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/OpenAIImageModelsConfigurationController/deleteOpenAIImageModelConfig` | deleteOpenAIImageModelConfig |
| GET | `/brain/api/admin/OpenAIImageModelsConfigurationController/findOpenAIImageModelConfigByCode` | findOpenAIImageModelConfigByCode |
| POST | `/brain/api/admin/OpenAIImageModelsConfigurationController/getOpenAIImageModels` | getOpenAIImageModels |
| POST | `/brain/api/admin/OpenAIImageModelsConfigurationController/insertOpenAIImageModelConfig` | insertOpenAIImageModelConfig |
| POST | `/brain/api/admin/OpenAIImageModelsConfigurationController/updateOpenAIImageModelConfig` | updateOpenAIImageModelConfig |

### `open-ai-text-to-speech-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/OpenAITextToSpeechModelsConfigurationController/deleteOpenAITextToSpeechModelConfig` | deleteOpenAITextToSpeechModelConfig |
| GET | `/brain/api/admin/OpenAITextToSpeechModelsConfigurationController/findOpenAITextToSpeechModelConfigByCode` | findOpenAITextToSpeechModelConfigByCode |
| POST | `/brain/api/admin/OpenAITextToSpeechModelsConfigurationController/getOpenAITextToSpeechModels` | getOpenAITextToSpeechModels |
| POST | `/brain/api/admin/OpenAITextToSpeechModelsConfigurationController/insertOpenAITextToSpeechModelConfig` | insertOpenAITextToSpeechModelConfig |
| POST | `/brain/api/admin/OpenAITextToSpeechModelsConfigurationController/updateOpenAITextToSpeechModelConfig` | updateOpenAITextToSpeechModelConfig |

### `open-ai-transcript-models-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/OpenAITranscriptModelsConfigurationController/deleteOpenAITranscriptModelConfig` | deleteOpenAITranscriptModelConfig |
| GET | `/brain/api/admin/OpenAITranscriptModelsConfigurationController/findOpenAITranscriptModelConfigByCode` | findOpenAITranscriptModelConfigByCode |
| POST | `/brain/api/admin/OpenAITranscriptModelsConfigurationController/getOpenAITranscriptModels` | getOpenAITranscriptModels |
| POST | `/brain/api/admin/OpenAITranscriptModelsConfigurationController/insertOpenAITranscriptModelConfig` | insertOpenAITranscriptModelConfig |
| POST | `/brain/api/admin/OpenAITranscriptModelsConfigurationController/updateOpenAITranscriptModelConfig` | updateOpenAITranscriptModelConfig |

### `projects-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/ProjectsController/deleteProject` | deleteProject |
| GET | `/brain/api/admin/ProjectsController/findChildProjects` | findChildProjects |
| GET | `/brain/api/admin/ProjectsController/findOtherKnowledgeBaseIncludableProjects` | findOtherKnowledgeBaseIncludableProjects |
| GET | `/brain/api/admin/ProjectsController/findProjectByCode` | findProjectByCode |
| GET | `/brain/api/admin/ProjectsController/findRootProjects` | findRootProjects |
| POST | `/brain/api/admin/ProjectsController/getChildDocuments` | getChildDocuments |
| GET | `/brain/api/admin/ProjectsController/getChildDocumentsOfDocument` | getChildDocumentsOfDocument |
| POST | `/brain/api/admin/ProjectsController/getChildFolders` | getChildFolders |
| GET | `/brain/api/admin/ProjectsController/getProjects` | getProjects |
| POST | `/brain/api/admin/ProjectsController/getRootDocuments` | getRootDocuments |
| POST | `/brain/api/admin/ProjectsController/getRootFolders` | getRootFolders |
| POST | `/brain/api/admin/ProjectsController/insertProject` | insertProject |
| POST | `/brain/api/admin/ProjectsController/searchProjects` | searchProjects |
| POST | `/brain/api/admin/ProjectsController/searchProjectsByQbe` | searchProjectsByQbe |
| POST | `/brain/api/admin/ProjectsController/updateProject` | updateProject |

### `prompt-templates-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/PromptTemplatesController/getDefaultPrompt` | getDefaultPrompt |
| POST | `/brain/api/admin/PromptTemplatesController/getDefaultPromptForChatModel` | getDefaultPromptForChatModel |
| POST | `/brain/api/admin/PromptTemplatesController/getDefaultPromptForChatModelReference` | getDefaultPromptForChatModelReference |

### `provider-deals-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/ProviderDealsController/assignApiKey` | assignApiKey |
| POST | `/brain/api/admin/ProviderDealsController/createProviderDeal` | createProviderDeal |
| POST | `/brain/api/admin/ProviderDealsController/deleteProviderDeal` | deleteProviderDeal |
| GET | `/brain/api/admin/ProviderDealsController/getConfiguredProviderIds` | getConfiguredProviderIds |
| GET | `/brain/api/admin/ProviderDealsController/getCurrencies` | getCurrencies |
| GET | `/brain/api/admin/ProviderDealsController/getProviderApiKeys` | getProviderApiKeys |
| GET | `/brain/api/admin/ProviderDealsController/getProviderCurrency` | getProviderCurrency |
| GET | `/brain/api/admin/ProviderDealsController/getProviderDeal` | getProviderDeal |
| GET | `/brain/api/admin/ProviderDealsController/getProviderDealProviderIds` | getProviderDealProviderIds |
| GET | `/brain/api/admin/ProviderDealsController/getProviderDeals` | getProviderDeals |
| GET | `/brain/api/admin/ProviderDealsController/getProviderModelPrices` | getProviderModelPrices |
| POST | `/brain/api/admin/ProviderDealsController/refreshImportedLimits` | refreshImportedLimits |
| POST | `/brain/api/admin/ProviderDealsController/removeApiKey` | removeApiKey |
| POST | `/brain/api/admin/ProviderDealsController/updateDescription` | updateDescription |
| POST | `/brain/api/admin/ProviderDealsController/updateFlatConditions` | updateFlatConditions |
| POST | `/brain/api/admin/ProviderDealsController/updateModelPricing` | updateModelPricing |
| POST | `/brain/api/admin/ProviderDealsController/updateProviderCurrency` | updateProviderCurrency |
| POST | `/brain/api/admin/ProviderDealsController/updateSpendingLimits` | updateSpendingLimits |

### `ranker-models-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/api/admin/RankerModelsController/getRankerModelTypes` | getRankerModelTypes |
| GET | `/brain/api/admin/RankerModelsController/getRuntimeConfiguredRankerModels` | getRuntimeConfiguredRankerModels |

### `searxng-search-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/SearxngSearchConfigurationController/deleteGSearxngSearchApiCredentials` | deleteGSearxngSearchApiCredentials |
| POST | `/brain/api/admin/SearxngSearchConfigurationController/fastInsertSearxngSearchApiCredentials` | fastInsertSearxngSearchApiCredentials |
| GET | `/brain/api/admin/SearxngSearchConfigurationController/getSearxngSearchApiCredentials` | getSearxngSearchApiCredentials |
| GET | `/brain/api/admin/SearxngSearchConfigurationController/getSearxngSearchStatus` | getSearxngSearchStatus |
| POST | `/brain/api/admin/SearxngSearchConfigurationController/insertGSearxngSearchApiCredentials` | insertGSearxngSearchApiCredentials |
| GET | `/brain/api/admin/SearxngSearchConfigurationController/searchGSearxngSearchApiCredentialsByCode` | searchGSearxngSearchApiCredentialsByCode |
| POST | `/brain/api/admin/SearxngSearchConfigurationController/updateGSearxngSearchApiCredentials` | updateGSearxngSearchApiCredentials |

### `serpapi-search-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/SerpapiSearchConfigurationController/deleteGSerpapiSearchApiCredentials` | deleteGSerpapiSearchApiCredentials |
| POST | `/brain/api/admin/SerpapiSearchConfigurationController/fastInsertSerpapiSearchApiCredentials` | fastInsertSerpapiSearchApiCredentials |
| GET | `/brain/api/admin/SerpapiSearchConfigurationController/getSerpapiSearchApiCredentials` | getSerpapiSearchApiCredentials |
| GET | `/brain/api/admin/SerpapiSearchConfigurationController/getSerpapiSearchStatus` | getSerpapiSearchStatus |
| POST | `/brain/api/admin/SerpapiSearchConfigurationController/insertGSerpapiSearchApiCredentials` | insertGSerpapiSearchApiCredentials |
| GET | `/brain/api/admin/SerpapiSearchConfigurationController/searchGSerpapiSearchApiCredentialsByCode` | searchGSerpapiSearchApiCredentialsByCode |
| POST | `/brain/api/admin/SerpapiSearchConfigurationController/updateGSerpapiSearchApiCredentials` | updateGSerpapiSearchApiCredentials |

### `tavily-search-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/TavilySearchConfigurationController/deleteGTavilySearchApiCredentials` | deleteGTavilySearchApiCredentials |
| POST | `/brain/api/admin/TavilySearchConfigurationController/fastInsertTavilySearchApiCredentials` | fastInsertTavilySearchApiCredentials |
| GET | `/brain/api/admin/TavilySearchConfigurationController/getTavilySearchApiCredentials` | getTavilySearchApiCredentials |
| GET | `/brain/api/admin/TavilySearchConfigurationController/getTavilySearchStatus` | getTavilySearchStatus |
| POST | `/brain/api/admin/TavilySearchConfigurationController/insertGTavilySearchApiCredentials` | insertGTavilySearchApiCredentials |
| GET | `/brain/api/admin/TavilySearchConfigurationController/searchGTavilySearchApiCredentialsByCode` | searchGTavilySearchApiCredentialsByCode |
| POST | `/brain/api/admin/TavilySearchConfigurationController/updateGTavilySearchApiCredentials` | updateGTavilySearchApiCredentials |

### `text-to-speech-models-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/TextToSpeechModelsController/checkTextToSpeechModelVoice` | checkTextToSpeechModelVoice |
| GET | `/brain/api/admin/TextToSpeechModelsController/getRuntimeConfiguredTextToSpeechModels` | getRuntimeConfiguredTextToSpeechModels |
| GET | `/brain/api/admin/TextToSpeechModelsController/getTextToSpeechModelTypes` | getTextToSpeechModelTypes |

### `transcript-models-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/TranscriptModelsController/checkTranscriptModelHearing` | checkTranscriptModelHearing |
| GET | `/brain/api/admin/TranscriptModelsController/getRuntimeConfiguredTranscriptModels` | getRuntimeConfiguredTranscriptModels |
| GET | `/brain/api/admin/TranscriptModelsController/getTranscriptModelTypes` | getTranscriptModelTypes |

### `ui-text-resources-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/brain/public/UITextResourcesController` | getI18n |
| GET | `/brain/public/UITextResourcesController/getUiTextResourcesModule` | getUiTextResourcesModule |
| POST | `/brain/public/UITextResourcesController/updateUIExistingTexts` | updateUIExistingTexts |

### `user-knowledge-base-browsing-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/user/UserKnowledgeBaseBrowsingController/browseKnowledgeBasePath` | browseKnowledgeBasePath |
| GET | `/brain/api/user/UserKnowledgeBaseBrowsingController/getAccessibleRootKnowledgeBases` | getAccessibleRootKnowledgeBases |
| POST | `/brain/api/user/UserKnowledgeBaseBrowsingController/getKnowledgeBaseNavigationStatus` | getKnowledgeBaseNavigationStatus |
| GET | `/brain/api/user/UserKnowledgeBaseBrowsingController/getKnowledgeBaseRoots` | getKnowledgeBaseRoots |
| POST | `/brain/api/user/UserKnowledgeBaseBrowsingController/getVisibleKnowledgeBaseByCodes` | getVisibleKnowledgeBaseByCodes |

### `waiting-conditions-admin-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/admin/WaitingConditionsAdminController/abandon` | adminAbandon |
| GET | `/brain/api/admin/WaitingConditionsAdminController/allWaitingConditions` | allWaitingConditions |
| POST | `/brain/api/admin/WaitingConditionsAdminController/goOnWithout` | adminGoOnWithout |

### `waiting-conditions-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/brain/api/users/WaitingConditionsController/abandon` | abandon |
| POST | `/brain/api/users/WaitingConditionsController/goOnWithout` | goOnWithout |
| GET | `/brain/api/users/WaitingConditionsController/waitingConditions` | waitingConditions |

## vectorizator.gebo.ai — port 13002 (`vectorizator-gebo-ai`) — context-path `/vectorizator`

3 controller(s), 6 endpoint(s):


### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/vectorizator/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/vectorizator/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/vectorizator/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `gebo-core-analisys-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/vectorizator/api/admin/GeboCoreAnalisysController/drillDown` | coreDrillDown |
| GET | `/vectorizator/api/admin/GeboCoreAnalisysController/getTopLevelKnowledgeBaseCategory` | getTopLevelKnowledgeBaseCategory |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/vectorizator/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

## graphicator.gebo.ai — port 13003 (`graphicator-gebo-ai`) — context-path `/graphicator`

3 controller(s), 13 endpoint(s):


### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/graphicator/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/graphicator/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/graphicator/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `graph-rag-configuration-controller`
| Method | Path | Operation |
|---|---|---|
| DELETE | `/graphicator/api/admin/GraphRagConfigurationController/deleteGraphRagExtractionConfig` | deleteGraphRagExtractionConfig |
| GET | `/graphicator/api/admin/GraphRagConfigurationController/findGraphRagExtractionConfigByCode` | findGraphRagExtractionConfigByCode |
| GET | `/graphicator/api/admin/GraphRagConfigurationController/findGraphRagExtractionConfigByKnowledgeBase` | findGraphRagExtractionConfigByKnowledgeBase |
| GET | `/graphicator/api/admin/GraphRagConfigurationController/findGraphRagExtractionConfigByKnowledgeBaseAndProjectCode` | findGraphRagExtractionConfigByKnowledgeBaseAndProjectCode |
| POST | `/graphicator/api/admin/GraphRagConfigurationController/findGraphRagExtractionConfigByProjectEndpointGObjectRef` | findGraphRagExtractionConfigByProjectEndpointGObjectRef |
| GET | `/graphicator/api/admin/GraphRagConfigurationController/getDefaultGraphRagExtractionConfig` | getDefaultGraphRagExtractionConfig |
| GET | `/graphicator/api/admin/GraphRagConfigurationController/getSystemGraphRagExtractionConfig` | getSystemGraphRagExtractionConfig |
| POST | `/graphicator/api/admin/GraphRagConfigurationController/instertGraphRagExtractionConfig` | instertGraphRagExtractionConfig |
| POST | `/graphicator/api/admin/GraphRagConfigurationController/saveGraphRagExtractionConfig` | saveGraphRagExtractionConfig |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/graphicator/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

## chunker.gebo.ai — port 13004 (`chunker-gebo-ai`) — context-path `/chunker`

5 controller(s), 18 endpoint(s):


### `document-content-streamer-with-cache-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/chunker/api/DocumentContentStreamerWithCacheController/streamDocumentReference` | streamDocumentReference |
| POST | `/chunker/api/DocumentContentStreamerWithCacheController/streamSearchResult` | streamSearchResult |

### `documents-cache-service-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/chunker/api/DocumentsCacheServiceController/cacheDocument` | cacheDocument |
| POST | `/chunker/api/DocumentsCacheServiceController/streamDocument` | streamDocument |

### `documents-chunk-service-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/chunker/api/DocumentsChunkServiceController/createChunkingSession` | createChunkingSession |
| POST | `/chunker/api/DocumentsChunkServiceController/disposeChunkingSession` | disposeChunkingSession |
| POST | `/chunker/api/DocumentsChunkServiceController/getCachedChunkSet` | getCachedChunkSet |
| POST | `/chunker/api/DocumentsChunkServiceController/getChunkSet` | getChunkSet |
| POST | `/chunker/api/DocumentsChunkServiceController/getNextChunkSet` | getNextChunkSet |
| POST | `/chunker/api/DocumentsChunkServiceController/prepareChunks` | prepareChunks |
| GET | `/chunker/api/DocumentsChunkServiceController/retrieveChunkingSession` | retrieveChunkingSession |
| POST | `/chunker/api/DocumentsChunkServiceController/streamChunks` | streamChunks |
| POST | `/chunker/api/DocumentsChunkServiceController/streamChunksBatch` | streamChunksBatch |
| POST | `/chunker/api/DocumentsChunkServiceController/streamChunksReactive` | streamChunksReactive |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/chunker/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/chunker/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/chunker/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/chunker/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

## git.gebo.ai — port 13005 (`git-gebo-ai`) — context-path `/git`

7 controller(s), 23 endpoint(s):


### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/git/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/git/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/git/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/git/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/git/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/git/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/git/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `git-systems-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/git/api/admin/GITSystemsController/deleteGitEndpoint` | deleteGitEndpoint |
| POST | `/git/api/admin/GITSystemsController/deleteGitSystem` | deleteGitSystem |
| GET | `/git/api/admin/GITSystemsController/findGitEndpointsByProject` | findGitEndpointsByProject |
| POST | `/git/api/admin/GITSystemsController/findGitEndpointsByQbe` | findGitEndpointsByQbe |
| POST | `/git/api/admin/GITSystemsController/getBranchesList` | getBranchesList |
| GET | `/git/api/admin/GITSystemsController/getGitSystemTypes` | getGitSystemTypes |
| GET | `/git/api/admin/GITSystemsController/getGitSystems` | getGitSystems |
| POST | `/git/api/admin/GITSystemsController/insertGitEndpoint` | insertGitEndpoint |
| POST | `/git/api/admin/GITSystemsController/insertGitSystem` | insertGitSystem |
| POST | `/git/api/admin/GITSystemsController/publishGitEndpoint` | publishGitEndpoint |
| POST | `/git/api/admin/GITSystemsController/updateGitEndpoint` | updateGitEndpoint |
| POST | `/git/api/admin/GITSystemsController/updateGitSystem` | updateGitSystem |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/git/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/git/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/git/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/git/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |

## filesystem.gebo.ai — port 13006 (`filesystem-gebo-ai`) — context-path `/filesystem`

9 controller(s), 31 endpoint(s):


### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/filesystem/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/filesystem/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/filesystem/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `file-system-shares-setting-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/filesystem/api/admin/FileSystemSharesSettingController/checkCanBeInsertedFileSystemShareReference` | checkCanBeInsertedFileSystemShareReference |
| POST | `/filesystem/api/admin/FileSystemSharesSettingController/deleteFileSystemShareReference` | deleteFileSystemShareReference |
| GET | `/filesystem/api/admin/FileSystemSharesSettingController/getFileSystemShareReferenceByCode` | getFileSystemShareReferenceByCode |
| POST | `/filesystem/api/admin/FileSystemSharesSettingController/getGFileSystemNodeChildrens` | getGFileSystemNodeChildrens |
| POST | `/filesystem/api/admin/FileSystemSharesSettingController/getGFileSystemNodeNavigationStatus` | getGFileSystemNodeNavigationStatus |
| GET | `/filesystem/api/admin/FileSystemSharesSettingController/getRootGFileSystemNodes` | getRootGFileSystemNodes |
| GET | `/filesystem/api/admin/FileSystemSharesSettingController/getSharedFileSystemsActualConfiguration` | getSharedFileSystemsActualConfiguration |
| POST | `/filesystem/api/admin/FileSystemSharesSettingController/getUsedFilesystemShares` | getUsedFilesystemShares |
| POST | `/filesystem/api/admin/FileSystemSharesSettingController/insertFileSystemShareReference` | insertFileSystemShareReference |

### `file-systems-browsing-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/filesystem/api/admin/FileSystemsBrowsingController/browseSharedFilesystemRootsPath` | browseSharedFilesystemRootsPath |
| POST | `/filesystem/api/admin/FileSystemsBrowsingController/getSharedFilesystemNavigationStatus` | getSharedFilesystemNavigationStatus |
| GET | `/filesystem/api/admin/FileSystemsBrowsingController/getSharedFilesystemRoots` | getSharedFilesystemRoots |

### `file-systems-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/filesystem/api/admin/FileSystemsController/deleteFilesystemEndpoint` | deleteFilesystemEndpoint |
| GET | `/filesystem/api/admin/FileSystemsController/findFileSystemEndpointsByProject` | findFileSystemEndpointsByProject |
| POST | `/filesystem/api/admin/FileSystemsController/findFileSystemEndpointsByQbe` | findFileSystemEndpointsByQbe |
| GET | `/filesystem/api/admin/FileSystemsController/getFileSystemSystemTypes` | getFileSystemSystemTypes |
| GET | `/filesystem/api/admin/FileSystemsController/getFileSystemSystems` | getFileSystemSystems |
| POST | `/filesystem/api/admin/FileSystemsController/insertFilesystemEndpoint` | insertFilesystemEndpoint |
| POST | `/filesystem/api/admin/FileSystemsController/publishFilesystemEndpoint` | publishFilesystemEndpoint |
| POST | `/filesystem/api/admin/FileSystemsController/updateFilesystemEndpoint` | updateFilesystemEndpoint |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/filesystem/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/filesystem/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/filesystem/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/filesystem/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/filesystem/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/filesystem/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/filesystem/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/filesystem/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |

## uploads.gebo.ai — port 13007 (`uploads-gebo-ai`) — context-path `/uploads`

9 controller(s), 31 endpoint(s):


### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/uploads/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/uploads/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/uploads/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `file-upload-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/uploads/api/admin/FileUploadController/getHandShakeCode` | getHandShakeCode |
| POST | `/uploads/api/admin/FileUploadController/upload/{handShakeCode}` | uploadUploadsEndpoint |
| POST | `/uploads/api/admin/FileUploadController/uploadToEndpoint/{endpointCode}` | uploadToEndpoint |

### `file-uploads-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/uploads/api/admin/FileUploadsController/createUploadsFolder` | createUploadsFolder |
| POST | `/uploads/api/admin/FileUploadsController/deleteUploadedFiles` | deleteUploadedFiles |
| POST | `/uploads/api/admin/FileUploadsController/deleteUploadsEndpoint` | deleteUploadsEndpoint |
| GET | `/uploads/api/admin/FileUploadsController/findUploadsEndpointsByProject` | findUploadsEndpointsByProject |
| POST | `/uploads/api/admin/FileUploadsController/findUploadsEndpointsByQbe` | findUploadsEndpointsByQbe |
| GET | `/uploads/api/admin/FileUploadsController/getFileSystemSystemTypes` | getUploadsSystemTypes |
| GET | `/uploads/api/admin/FileUploadsController/getUploadableFilesExtensions` | getUploadableFilesExtensions |
| GET | `/uploads/api/admin/FileUploadsController/getUploadsSystems` | getUploadsSystems |
| POST | `/uploads/api/admin/FileUploadsController/insertUploadsEndpoint` | insertUploadsEndpoint |
| GET | `/uploads/api/admin/FileUploadsController/listUploadedFiles` | listUploadedFiles |
| GET | `/uploads/api/admin/FileUploadsController/listUploadedFilesTree` | listUploadedFilesTree |
| POST | `/uploads/api/admin/FileUploadsController/publishUploadsEndpoint` | publishUploadsEndpoint |
| POST | `/uploads/api/admin/FileUploadsController/updateUploadsEndpoint` | updateUploadsEndpoint |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/uploads/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/uploads/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/uploads/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/uploads/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/uploads/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/uploads/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/uploads/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/uploads/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |

### `uploads-browsing-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/uploads/api/admin/UploadsBrowsingController/browseUploadsEndpointPath` | browseUploadsEndpointPath |
| POST | `/uploads/api/admin/UploadsBrowsingController/getUploadsEndpointNavigationStatus` | getUploadsEndpointNavigationStatus |
| GET | `/uploads/api/admin/UploadsBrowsingController/getUploadsEndpointRoots` | getUploadsEndpointRoots |
| GET | `/uploads/api/admin/UploadsBrowsingController/serveUploadsEndpointFile` | serveUploadsEndpointFile |

## userspace.gebo.ai — port 13008 (`userspace-gebo-ai`) — context-path `/userspace`

8 controller(s), 30 endpoint(s):


### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/userspace/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/userspace/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/userspace/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/userspace/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/userspace/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/userspace/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/userspace/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/userspace/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/userspace/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/userspace/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/userspace/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |

### `userspace-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/userspace/api/user/UserspaceController/deleteUserKnowledgebase` | deleteUserKnowledgebase |
| POST | `/userspace/api/user/UserspaceController/deleteUserspaceFiles` | deleteUserspaceFiles |
| POST | `/userspace/api/user/UserspaceController/deleteUserspaceFolder` | deleteUserspaceFolder |
| GET | `/userspace/api/user/UserspaceController/findUserKnowledgebaseByCode` | findUserKnowledgebaseByCode |
| POST | `/userspace/api/user/UserspaceController/findUserspaceFileByCodes` | findUserspaceFileByCodes |
| GET | `/userspace/api/user/UserspaceController/findUserspaceFolderByCode` | findUserspaceFolderByCode |
| GET | `/userspace/api/user/UserspaceController/getPersonalKnowledgebases` | getPersonalKnowledgebases |
| POST | `/userspace/api/user/UserspaceController/getPublishingStatus` | getPublishingStatus |
| POST | `/userspace/api/user/UserspaceController/listChildPersonalKnowledgebases` | listChildPersonalKnowledgebases |
| GET | `/userspace/api/user/UserspaceController/listUserspaceFiles` | listUserspaceFiles |
| GET | `/userspace/api/user/UserspaceController/listUserspaceFolders` | listUserspaceFolders |
| POST | `/userspace/api/user/UserspaceController/newUserKnowledgebase` | newUserKnowledgebase |
| POST | `/userspace/api/user/UserspaceController/newUserspaceFolder` | newUserspaceFolder |
| POST | `/userspace/api/user/UserspaceController/publishFolder` | publishFolder |
| POST | `/userspace/api/user/UserspaceController/publishUserspaceProjectEndpoint` | publishUserspaceProjectEndpoint |
| POST | `/userspace/api/user/UserspaceController/transferUploadsToUserSpaceAndPublish` | transferUploadsToUserSpaceAndPublish |
| POST | `/userspace/api/user/UserspaceController/updateUserKnowledgebase` | updateUserKnowledgebase |
| POST | `/userspace/api/user/UserspaceController/updateUserspaceFolder` | updateUserspaceFolder |

### `userspace-upload-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/userspace/api/user/UserspaceUploadController/upload/{userspaceFolderCode}` | uploadUserspace |

## sharepoint.gebo.ai — port 13009 (`sharepoint-gebo-ai`) — context-path `/sharepoint`

9 controller(s), 46 endpoint(s):


### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/sharepoint/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/sharepoint/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/sharepoint/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/sharepoint/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/sharepoint/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/sharepoint/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/sharepoint/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/sharepoint/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/sharepoint/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/sharepoint/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/sharepoint/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |

### `share-point-search-service-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/sharepoint/api/users/SharePointSearchServiceController/aggregate` | restAggregateSharePoint |
| POST | `/sharepoint/api/users/SharePointSearchServiceController/createCustomTemplateParamsMap` | restCreateCustomTemplateParamsMapSharePoint |
| POST | `/sharepoint/api/users/SharePointSearchServiceController/extractRelatedAnalisysReferences` | restExtractRelatedAnalisysReferencesSharePoint |
| GET | `/sharepoint/api/users/SharePointSearchServiceController/findSystemById` | restFindSystemByIdSharePoint |
| POST | `/sharepoint/api/users/SharePointSearchServiceController/findSystemBySearchResult` | restFindSystemBySearchResultSharePoint |
| GET | `/sharepoint/api/users/SharePointSearchServiceController/getCachedCatalogues` | restGetCachedCataloguesSharePoint |
| GET | `/sharepoint/api/users/SharePointSearchServiceController/getCataloguesListSample` | restGetCataloguesListSampleSharePoint |
| GET | `/sharepoint/api/users/SharePointSearchServiceController/getDescription` | restGetDescriptionSharePoint |
| GET | `/sharepoint/api/users/SharePointSearchServiceController/getId` | restGetIdSharePoint |
| GET | `/sharepoint/api/users/SharePointSearchServiceController/getMessagingModuleId` | restGetMessagingModuleIdSharePoint |
| GET | `/sharepoint/api/users/SharePointSearchServiceController/getNativePromptTemplateUseCode` | restGetNativePromptTemplateUseCodeSharePoint |
| GET | `/sharepoint/api/users/SharePointSearchServiceController/getProductId` | restGetProductIdSharePoint |
| GET | `/sharepoint/api/users/SharePointSearchServiceController/getQueriesGenerationPromptUseCode` | restGetQueriesGenerationPromptUseCodeSharePoint |
| GET | `/sharepoint/api/users/SharePointSearchServiceController/getSearchableSystems` | restGetSearchableSystemsSharePoint |
| GET | `/sharepoint/api/users/SharePointSearchServiceController/isEnabled` | restIsEnabledSharePoint |
| POST | `/sharepoint/api/users/SharePointSearchServiceController/nativeSearch` | restNativeSearchSharePoint |
| POST | `/sharepoint/api/users/SharePointSearchServiceController/search` | restSearchSharePoint |

### `sharepoint-browsing-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/sharepoint/api/admin/SharepointBrowsingController/browseSharepointPath` | browseSharepointPath |
| POST | `/sharepoint/api/admin/SharepointBrowsingController/getSharepointNavigationStatus` | getSharepointNavigationStatus |
| GET | `/sharepoint/api/admin/SharepointBrowsingController/getSharepointRoots` | getSharepointRoots |

### `sharepoint-systems-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/sharepoint/api/admin/SharepointSystemsController/deleteSharepointEndpoint` | deleteSharepointEndpoint |
| POST | `/sharepoint/api/admin/SharepointSystemsController/deleteSharepointSystem` | deleteSharepointSystem |
| POST | `/sharepoint/api/admin/SharepointSystemsController/fastSharepointConfig` | fastSharepointConfig |
| GET | `/sharepoint/api/admin/SharepointSystemsController/findSharepointEndpointsByCode` | findSharepointEndpointsByCode |
| GET | `/sharepoint/api/admin/SharepointSystemsController/findSharepointEndpointsByProject` | findSharepointEndpointsByProject |
| POST | `/sharepoint/api/admin/SharepointSystemsController/findSharepointEndpointsByQbe` | findSharepointEndpointsByQbe |
| GET | `/sharepoint/api/admin/SharepointSystemsController/findSharepointSystemByCode` | findSharepointSystemByCode |
| GET | `/sharepoint/api/admin/SharepointSystemsController/getSharepointSystemType` | getSharepointSystemTypes |
| GET | `/sharepoint/api/admin/SharepointSystemsController/getSharepointSystems` | getSharepointSystems |
| POST | `/sharepoint/api/admin/SharepointSystemsController/insertSharepointEndpoint` | insertSharepointEndpoint |
| POST | `/sharepoint/api/admin/SharepointSystemsController/insertSharepointSystem` | insertSharepointSystem |
| POST | `/sharepoint/api/admin/SharepointSystemsController/publishSharepointEndpoint` | publishSharepointEndpoint |
| POST | `/sharepoint/api/admin/SharepointSystemsController/testSharepointSystem` | testSharepointSystem |
| POST | `/sharepoint/api/admin/SharepointSystemsController/updateSharepointEndpoint` | updateSharepointEndpoint |
| POST | `/sharepoint/api/admin/SharepointSystemsController/updateSharepointSystem` | updateSharepointSystem |

## confluence.gebo.ai — port 13010 (`confluence-gebo-ai`) — context-path `/confluence`

9 controller(s), 46 endpoint(s):


### `confluence-browsing-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/confluence/api/admin/ConfluenceBrowsingController/browseConfluencePath` | browseConfluencePath |
| POST | `/confluence/api/admin/ConfluenceBrowsingController/getConfluenceNavigationStatus` | getConfluenceNavigationStatus |
| GET | `/confluence/api/admin/ConfluenceBrowsingController/getConfluenceRoots` | getConfluenceRoots |

### `confluence-search-service-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/confluence/api/users/ConfluenceSearchServiceController/aggregate` | restAggregateConfluence |
| POST | `/confluence/api/users/ConfluenceSearchServiceController/createCustomTemplateParamsMap` | restCreateCustomTemplateParamsMapConfluence |
| POST | `/confluence/api/users/ConfluenceSearchServiceController/extractRelatedAnalisysReferences` | restExtractRelatedAnalisysReferencesConfluence |
| GET | `/confluence/api/users/ConfluenceSearchServiceController/findSystemById` | restFindSystemByIdConfluence |
| POST | `/confluence/api/users/ConfluenceSearchServiceController/findSystemBySearchResult` | restFindSystemBySearchResultConfluence |
| GET | `/confluence/api/users/ConfluenceSearchServiceController/getCachedCatalogues` | restGetCachedCataloguesConfluence |
| GET | `/confluence/api/users/ConfluenceSearchServiceController/getCataloguesListSample` | restGetCataloguesListSampleConfluence |
| GET | `/confluence/api/users/ConfluenceSearchServiceController/getDescription` | restGetDescriptionConfluence |
| GET | `/confluence/api/users/ConfluenceSearchServiceController/getId` | restGetIdConfluence |
| GET | `/confluence/api/users/ConfluenceSearchServiceController/getMessagingModuleId` | restGetMessagingModuleIdConfluence |
| GET | `/confluence/api/users/ConfluenceSearchServiceController/getNativePromptTemplateUseCode` | restGetNativePromptTemplateUseCodeConfluence |
| GET | `/confluence/api/users/ConfluenceSearchServiceController/getProductId` | restGetProductIdConfluence |
| GET | `/confluence/api/users/ConfluenceSearchServiceController/getQueriesGenerationPromptUseCode` | restGetQueriesGenerationPromptUseCodeConfluence |
| GET | `/confluence/api/users/ConfluenceSearchServiceController/getSearchableSystems` | restGetSearchableSystemsConfluence |
| GET | `/confluence/api/users/ConfluenceSearchServiceController/isEnabled` | restIsEnabledConfluence |
| POST | `/confluence/api/users/ConfluenceSearchServiceController/nativeSearch` | restNativeSearchConfluence |
| POST | `/confluence/api/users/ConfluenceSearchServiceController/search` | restSearchConfluence |

### `confluence-systems-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/confluence/api/admin/ConfluenceSystemsController/deleteConfluenceEndpoint` | deleteConfluenceEndpoint |
| POST | `/confluence/api/admin/ConfluenceSystemsController/deleteConfluenceSystem` | deleteConfluenceSystem |
| POST | `/confluence/api/admin/ConfluenceSystemsController/fastConfluenceConfig` | fastConfluenceConfig |
| GET | `/confluence/api/admin/ConfluenceSystemsController/findConfluenceEndpointsByCode` | findConfluenceEndpointsByCode |
| GET | `/confluence/api/admin/ConfluenceSystemsController/findConfluenceEndpointsByProject` | findConfluenceEndpointsByProject |
| POST | `/confluence/api/admin/ConfluenceSystemsController/findConfluenceEndpointsByQbe` | findConfluenceEndpointsByQbe |
| GET | `/confluence/api/admin/ConfluenceSystemsController/findConfluenceSystemByCode` | findConfluenceSystemByCode |
| GET | `/confluence/api/admin/ConfluenceSystemsController/getConfluenceSystemType` | getConfluenceSystemTypes |
| GET | `/confluence/api/admin/ConfluenceSystemsController/getConfluenceSystems` | getConfluenceSystems |
| POST | `/confluence/api/admin/ConfluenceSystemsController/insertConfluenceEndpoint` | insertConfluenceEndpoint |
| POST | `/confluence/api/admin/ConfluenceSystemsController/insertConfluenceSystem` | insertConfluenceSystem |
| POST | `/confluence/api/admin/ConfluenceSystemsController/publishConfluenceEndpoint` | publishConfluenceEndpoint |
| POST | `/confluence/api/admin/ConfluenceSystemsController/testConfluenceSystem` | testConfluenceSystem |
| POST | `/confluence/api/admin/ConfluenceSystemsController/updateConfluenceEndpoint` | updateConfluenceEndpoint |
| POST | `/confluence/api/admin/ConfluenceSystemsController/updateConfluenceSystem` | updateConfluenceSystem |

### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/confluence/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/confluence/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/confluence/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/confluence/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/confluence/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/confluence/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/confluence/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/confluence/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/confluence/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/confluence/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/confluence/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |

## jira.gebo.ai — port 13011 (`jira-gebo-ai`) — context-path `/jira`

9 controller(s), 46 endpoint(s):


### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/jira/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/jira/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/jira/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/jira/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/jira/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/jira/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/jira/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/jira/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `jira-browsing-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/jira/api/admin/JiraBrowsingController/browseJiraPath` | browseJiraPath |
| POST | `/jira/api/admin/JiraBrowsingController/getJiraNavigationStatus` | getJiraNavigationStatus |
| GET | `/jira/api/admin/JiraBrowsingController/getJiraRoots` | getJiraRoots |

### `jira-search-service-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/jira/api/users/JiraSearchServiceController/aggregate` | restAggregateJira |
| POST | `/jira/api/users/JiraSearchServiceController/createCustomTemplateParamsMap` | restCreateCustomTemplateParamsMapJira |
| POST | `/jira/api/users/JiraSearchServiceController/extractRelatedAnalisysReferences` | restExtractRelatedAnalisysReferencesJira |
| GET | `/jira/api/users/JiraSearchServiceController/findSystemById` | restFindSystemByIdJira |
| POST | `/jira/api/users/JiraSearchServiceController/findSystemBySearchResult` | restFindSystemBySearchResultJira |
| GET | `/jira/api/users/JiraSearchServiceController/getCachedCatalogues` | restGetCachedCataloguesJira |
| GET | `/jira/api/users/JiraSearchServiceController/getCataloguesListSample` | restGetCataloguesListSampleJira |
| GET | `/jira/api/users/JiraSearchServiceController/getDescription` | restGetDescriptionJira |
| GET | `/jira/api/users/JiraSearchServiceController/getId` | restGetIdJira |
| GET | `/jira/api/users/JiraSearchServiceController/getMessagingModuleId` | restGetMessagingModuleIdJira |
| GET | `/jira/api/users/JiraSearchServiceController/getNativePromptTemplateUseCode` | restGetNativePromptTemplateUseCodeJira |
| GET | `/jira/api/users/JiraSearchServiceController/getProductId` | restGetProductIdJira |
| GET | `/jira/api/users/JiraSearchServiceController/getQueriesGenerationPromptUseCode` | restGetQueriesGenerationPromptUseCodeJira |
| GET | `/jira/api/users/JiraSearchServiceController/getSearchableSystems` | restGetSearchableSystemsJira |
| GET | `/jira/api/users/JiraSearchServiceController/isEnabled` | restIsEnabledJira |
| POST | `/jira/api/users/JiraSearchServiceController/nativeSearch` | restNativeSearchJira |
| POST | `/jira/api/users/JiraSearchServiceController/search` | restSearchJira |

### `jira-systems-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/jira/api/admin/JiraSystemsController/deleteJiraEndpoint` | deleteJiraEndpoint |
| POST | `/jira/api/admin/JiraSystemsController/deleteJiraSystem` | deleteJiraSystem |
| POST | `/jira/api/admin/JiraSystemsController/fastJiraConfig` | fastJiraConfig |
| GET | `/jira/api/admin/JiraSystemsController/findJiraEndpointsByCode` | findJiraEndpointsByCode |
| GET | `/jira/api/admin/JiraSystemsController/findJiraEndpointsByProject` | findJiraEndpointsByProject |
| POST | `/jira/api/admin/JiraSystemsController/findJiraEndpointsByQbe` | findJiraEndpointsByQbe |
| GET | `/jira/api/admin/JiraSystemsController/findJiraSystemByCode` | findJiraSystemByCode |
| GET | `/jira/api/admin/JiraSystemsController/getJiraSystemType` | getJiraSystemTypes |
| GET | `/jira/api/admin/JiraSystemsController/getJiraSystems` | getJiraSystems |
| POST | `/jira/api/admin/JiraSystemsController/insertJiraEndpoint` | insertJiraEndpoint |
| POST | `/jira/api/admin/JiraSystemsController/insertJiraSystem` | insertJiraSystem |
| POST | `/jira/api/admin/JiraSystemsController/publishJiraEndpoint` | publishJiraEndpoint |
| POST | `/jira/api/admin/JiraSystemsController/testJiraSystem` | testJiraSystem |
| POST | `/jira/api/admin/JiraSystemsController/updateJiraEndpoint` | updateJiraEndpoint |
| POST | `/jira/api/admin/JiraSystemsController/updateJiraSystem` | updateJiraSystem |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/jira/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/jira/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/jira/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |

## aws-s3.gebo.ai — port 13012 (`aws-s3-gebo-ai`) — context-path `/aws-s3`

8 controller(s), 27 endpoint(s):


### `aws-s-3-browsing-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/aws-s3/api/admin/AwsS3BrowsingController/browseAwsS3Path` | browseAwsS3Path |
| GET | `/aws-s3/api/admin/AwsS3BrowsingController/getAwsS3Roots` | getAwsS3Roots |

### `aws-s-3-systems-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/aws-s3/api/admin/AwsS3SystemsController/deleteAwsS3ProjectEndpoint` | deleteAwsS3ProjectEndpoint |
| POST | `/aws-s3/api/admin/AwsS3SystemsController/deleteAwsS3System` | deleteAwsS3System |
| POST | `/aws-s3/api/admin/AwsS3SystemsController/fastAwsS3Config` | fastAwsS3Config |
| GET | `/aws-s3/api/admin/AwsS3SystemsController/findAwsS3EndpointsByProject` | findAwsS3EndpointsByProject |
| POST | `/aws-s3/api/admin/AwsS3SystemsController/findAwsS3EndpointsByQbe` | findAwsS3EndpointsByQbe |
| GET | `/aws-s3/api/admin/AwsS3SystemsController/findAwsS3ProjectEndpointByCode` | findAwsS3ProjectEndpointByCode |
| GET | `/aws-s3/api/admin/AwsS3SystemsController/findAwsS3SystemByCode` | findAwsS3SystemByCode |
| GET | `/aws-s3/api/admin/AwsS3SystemsController/getAwsS3SystemType` | getAwsS3SystemType |
| GET | `/aws-s3/api/admin/AwsS3SystemsController/getAwsS3Systems` | getAwsS3Systems |
| POST | `/aws-s3/api/admin/AwsS3SystemsController/insertAwsS3ProjectEndpoint` | insertAwsS3ProjectEndpoint |
| POST | `/aws-s3/api/admin/AwsS3SystemsController/insertAwsS3System` | insertAwsS3System |
| POST | `/aws-s3/api/admin/AwsS3SystemsController/publishAwsS3ProjectEndpoint` | publishAwsS3ProjectEndpoint |
| POST | `/aws-s3/api/admin/AwsS3SystemsController/updateAwsS3ProjectEndpoint` | updateAwsS3ProjectEndpoint |
| POST | `/aws-s3/api/admin/AwsS3SystemsController/updateAwsS3System` | updateAwsS3System |

### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/aws-s3/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/aws-s3/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/aws-s3/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/aws-s3/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/aws-s3/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/aws-s3/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/aws-s3/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/aws-s3/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/aws-s3/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/aws-s3/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/aws-s3/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |

## googledrive.gebo.ai — port 13013 (`googledrive-gebo-ai`) — context-path `/googledrive`

10 controller(s), 44 endpoint(s):


### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/googledrive/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/googledrive/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/googledrive/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/googledrive/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/googledrive/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/googledrive/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/googledrive/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `google-drive-browsing-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/googledrive/api/admin/GoogleDriveBrowsingController/browseGoogleDrivePath` | browseGoogleDrivePath |
| GET | `/googledrive/api/admin/GoogleDriveBrowsingController/getGoogleDriveRoots` | getGoogleDriveRoots |

### `google-drive-search-service-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/googledrive/api/users/GoogleDriveSearchServiceController/aggregate` | restAggregateGoogleDrive |
| POST | `/googledrive/api/users/GoogleDriveSearchServiceController/extractRelatedAnalisysReferences` | restExtractRelatedAnalisysReferencesGoogleDrive |
| GET | `/googledrive/api/users/GoogleDriveSearchServiceController/findSystemById` | restFindSystemByIdGoogleDrive |
| POST | `/googledrive/api/users/GoogleDriveSearchServiceController/findSystemBySearchResult` | restFindSystemBySearchResultGoogleDrive |
| GET | `/googledrive/api/users/GoogleDriveSearchServiceController/getCachedCatalogues` | restGetCachedCataloguesGoogleDrive |
| GET | `/googledrive/api/users/GoogleDriveSearchServiceController/getCataloguesListSample` | restGetCataloguesListSampleGoogleDrive |
| GET | `/googledrive/api/users/GoogleDriveSearchServiceController/getDescription` | restGetDescriptionGoogleDrive |
| GET | `/googledrive/api/users/GoogleDriveSearchServiceController/getId` | restGetIdGoogleDrive |
| GET | `/googledrive/api/users/GoogleDriveSearchServiceController/getMessagingModuleId` | restGetMessagingModuleIdGoogleDrive |
| GET | `/googledrive/api/users/GoogleDriveSearchServiceController/getProductId` | restGetProductIdGoogleDrive |
| GET | `/googledrive/api/users/GoogleDriveSearchServiceController/getQueriesGenerationPromptUseCode` | restGetQueriesGenerationPromptUseCodeGoogleDrive |
| GET | `/googledrive/api/users/GoogleDriveSearchServiceController/getSearchableSystems` | restGetSearchableSystemsGoogleDrive |
| GET | `/googledrive/api/users/GoogleDriveSearchServiceController/isEnabled` | restIsEnabledGoogleDrive |
| POST | `/googledrive/api/users/GoogleDriveSearchServiceController/search` | restSearchGoogleDrive |

### `google-drive-systems-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/googledrive/api/admin/GoogleDriveSystemsController/deleteGoogleDriveProjectEndpoint` | deleteGoogleDriveProjectEndpoint |
| POST | `/googledrive/api/admin/GoogleDriveSystemsController/deleteGoogleDriveSystem` | deleteGoogleDriveSystem |
| POST | `/googledrive/api/admin/GoogleDriveSystemsController/fastGoogleDriveConfig` | fastGoogleDriveConfig |
| GET | `/googledrive/api/admin/GoogleDriveSystemsController/findGoogleDriveEndpointsByProject` | findGoogleDriveEndpointsByProject |
| POST | `/googledrive/api/admin/GoogleDriveSystemsController/findGoogleDriveEndpointsByQbe` | findGoogleDriveEndpointsByQbe |
| GET | `/googledrive/api/admin/GoogleDriveSystemsController/findGoogleDriveProjectEndpointByCode` | findGoogleDriveProjectEndpointByCode |
| GET | `/googledrive/api/admin/GoogleDriveSystemsController/findGoogleDriveSystemByCode` | findGoogleDriveSystemByCode |
| GET | `/googledrive/api/admin/GoogleDriveSystemsController/getGoogleDriveSystemType` | getGoogleDriveSystemType |
| GET | `/googledrive/api/admin/GoogleDriveSystemsController/getGoogleDriveSystems` | getGoogleDriveSystems |
| POST | `/googledrive/api/admin/GoogleDriveSystemsController/insertGoogleDriveProjectEndpoint` | insertGoogleDriveProjectEndpoint |
| POST | `/googledrive/api/admin/GoogleDriveSystemsController/insertGoogleDriveSystem` | insertGoogleDriveSystem |
| POST | `/googledrive/api/admin/GoogleDriveSystemsController/publishGoogleDriveProjectEndpoint` | publishGoogleDriveProjectEndpoint |
| POST | `/googledrive/api/admin/GoogleDriveSystemsController/updateGoogleDriveProjectEndpoint` | updateGoogleDriveProjectEndpoint |
| POST | `/googledrive/api/admin/GoogleDriveSystemsController/updateGoogleDriveSystem` | updateGoogleDriveSystem |

### `google-workspace-access-handshake-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/googledrive/api/users/start-workspace-access` | tryGoogleWorkspaceAccess |
| GET | `/googledrive/oauth2/google-workspace-redirect` | googleWorkspaceRedirect |
| GET | `/googledrive/oauth2/start-workspace-access-go` | startWorkspaceAccess |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/googledrive/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/googledrive/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/googledrive/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/googledrive/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |

## mcpclient.gebo.ai — port 13014 (`mcpclient-gebo-ai`) — context-path `/mcpclient`

8 controller(s), 22 endpoint(s):


### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/mcpclient/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/mcpclient/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/mcpclient/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/mcpclient/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/mcpclient/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/mcpclient/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/mcpclient/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/mcpclient/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/mcpclient/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/mcpclient/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/mcpclient/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |

### `mcp-client-browsing-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/mcpclient/api/admin/MCPClientBrowsingController/browseMCPClientPath` | browseMCPClientPath |
| POST | `/mcpclient/api/admin/MCPClientBrowsingController/getMCPClientNavigationStatus` | getMCPClientNavigationStatus |
| GET | `/mcpclient/api/admin/MCPClientBrowsingController/getMCPClientRoots` | getMCPClientRoots |

### `mcp-client-systems-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/mcpclient/api/admin/MCPClientSystemsController/deleteMCPClientEndpoint` | deleteMCPClientEndpoint |
| GET | `/mcpclient/api/admin/MCPClientSystemsController/findMCPClientEndpointsByCode` | findMCPClientEndpointsByCode |
| GET | `/mcpclient/api/admin/MCPClientSystemsController/findMCPClientEndpointsByProject` | findMCPClientEndpointsByProject |
| POST | `/mcpclient/api/admin/MCPClientSystemsController/findMCPClientEndpointsByQbe` | findMCPClientEndpointsByQbe |
| GET | `/mcpclient/api/admin/MCPClientSystemsController/getMCPClientSystemType` | getMCPClientSystemType |
| POST | `/mcpclient/api/admin/MCPClientSystemsController/insertMCPClientEndpoint` | insertMCPClientEndpoint |
| POST | `/mcpclient/api/admin/MCPClientSystemsController/publishMCPClientEndpoint` | publishMCPClientEndpoint |
| POST | `/mcpclient/api/admin/MCPClientSystemsController/updateMCPClientEndpoint` | updateMCPClientEndpoint |

## integration.gebo.ai — port 13015 (`integration-gebo-ai`) — context-path `/integration`

8 controller(s), 20 endpoint(s):


### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/integration/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/integration/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/integration/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/integration/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/integration/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/integration/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/integration/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `integration-input-controller`
| Method | Path | Operation |
|---|---|---|
| PUT | `/integration/api/application/IntegrationInputController/publishContents` | publishContents |
| GET | `/integration/api/application/IntegrationInputController/publishSync` | publishSync |
| POST | `/integration/api/application/IntegrationInputController/spoolDocument` | spoolDocumentEnvelope |
| PUT | `/integration/api/application/IntegrationInputController/spoolDocument` | spoolDocumentFile |

### `integration-systems-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/integration/api/admin/IntegrationSystemsController/deleteIntegrationProjectEndpoint` | deleteIntegrationProjectEndpoint |
| GET | `/integration/api/admin/IntegrationSystemsController/findIntegrationEndpointsByProject` | findIntegrationEndpointsByProject |
| POST | `/integration/api/admin/IntegrationSystemsController/insertIntegrationProjectEndpoint` | insertIntegrationProjectEndpoint |
| POST | `/integration/api/admin/IntegrationSystemsController/publishIntegrationProjectEndpoint` | publishIntegrationProjectEndpoint |
| POST | `/integration/api/admin/IntegrationSystemsController/updateIntegrationProjectEndpoint` | updateIntegrationProjectEndpoint |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/integration/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/integration/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/integration/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/integration/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |

## fulltextor.gebo.ai — port 13016 (`fulltextor-gebo-ai`) — context-path `/fulltextor`

2 controller(s), 4 endpoint(s):


### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/fulltextor/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/fulltextor/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/fulltextor/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/fulltextor/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

## eureka.gebo.ai — port 13017

_The Eureka **registry** itself; it is not a `swagger-on` service and exposes no `/v3/api-docs` — this is the registry dashboard/REST API (`/eureka/apps`), not a Gebo controller._


## heimdall.gebo.ai — port 13018 (`heimdall-gebo-ai`) — context-path `/heimdall`

24 controller(s), 83 endpoint(s):


### `acl-entries-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/heimdall/api/users/AclEntriesController/decodeAclAliases` | decodeAclAliases |
| POST | `/heimdall/api/users/AclEntriesController/encodeAclEntries` | encodeAclEntries |

### `auth-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/heimdall/auth/login` | authenticateUser |

### `auth-providers-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/heimdall/public/AuthProvidersController/getProviderClientConfig` | getProviderClientConfig |
| GET | `/heimdall/public/AuthProvidersController/listAuthProviders` | listAuthProviders |
| GET | `/heimdall/public/AuthProvidersController/listAvailableProvidersConfig` | listAvailableProvidersConfig |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/heimdall/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/heimdall/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/heimdall/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `gebo-fast-installation-setup-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/heimdall/public/GeboFastSetupController/createSetup` | createSetup |
| GET | `/heimdall/public/GeboFastSetupController/getInstallationStatus` | getInstallationStatus |

### `gebo-fast-work-folder-setup-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/heimdall/api/admin/GeboFastWorkFolderSetupController/configureWorkDirectory` | configureWorkDirectory |
| GET | `/heimdall/api/admin/GeboFastWorkFolderSetupController/getWorkDirectorySetupEnabled` | getWorkDirectorySetupEnabled |
| GET | `/heimdall/api/admin/GeboFastWorkFolderSetupController/getWorkDirectorySetupStatus` | getWorkDirectorySetupStatus |

### `generated-admin-api-key-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/heimdall/api/admin/GeneratedAdminApiKeyController/deleteAdminGeneratedApiKey` | deleteAdminGeneratedApiKey |
| POST | `/heimdall/api/admin/GeneratedAdminApiKeyController/generateAdminGeneratedApiKey` | generateAdminGeneratedApiKey |
| POST | `/heimdall/api/admin/GeneratedAdminApiKeyController/getAdminGeneratedApiKeyPagedList` | getAdminGeneratedApiKeyPagedList |
| GET | `/heimdall/api/admin/GeneratedAdminApiKeyController/isAdminGeneratedApiKeyGenerationAllowed` | isAdminGeneratedApiKeyGenerationAllowed |

### `generated-user-api-key-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/heimdall/api/users/GeneratedUserApiKeyController/deleteUserGeneratedApiKey` | deleteUserGeneratedApiKey |
| POST | `/heimdall/api/users/GeneratedUserApiKeyController/generateUserGeneratedApiKey` | generateUserGeneratedApiKey |
| POST | `/heimdall/api/users/GeneratedUserApiKeyController/getUserGeneratedApiKeyPagedList` | getUserGeneratedApiKeyPagedList |
| GET | `/heimdall/api/users/GeneratedUserApiKeyController/isUserGeneratedApiKeyGenerationAllowed` | isUserGeneratedApiKeyGenerationAllowed |

### `installation-cluster-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/heimdall/public/InstallationController/getInstallationId` | getInstallationId |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/heimdall/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `notifications-admin-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/heimdall/api/admin/NotificationsAdminController/getNotificationsDefault` | getNotificationsDefault |
| POST | `/heimdall/api/admin/NotificationsAdminController/resetNotificationsDefault` | resetNotificationsDefault |
| POST | `/heimdall/api/admin/NotificationsAdminController/setNotificationsDefault` | setNotificationsDefault |

### `notifications-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/heimdall/api/users/NotificationsController/getMyNotificationPreference` | getMyNotificationPreference |
| GET | `/heimdall/api/users/NotificationsController/getMyNotifications` | getMyNotifications |
| GET | `/heimdall/api/users/NotificationsController/getMyUnreadNotificationsCount` | getMyUnreadNotificationsCount |
| POST | `/heimdall/api/users/NotificationsController/markAllMyNotificationsRead` | markAllMyNotificationsRead |
| POST | `/heimdall/api/users/NotificationsController/markMyNotificationsRead` | markMyNotificationsRead |
| POST | `/heimdall/api/users/NotificationsController/setMyNotificationPreference` | setMyNotificationPreference |

### `o-auth-2-admin-controller`
| Method | Path | Operation |
|---|---|---|
| DELETE | `/heimdall/api/admin/OAuth2AdminController/deleteOauth2ProviderRegistration` | deleteOauth2ProviderRegistration |
| GET | `/heimdall/api/admin/OAuth2AdminController/findOauth2ProviderRegistrationByRegistrationId` | findOauth2ProviderRegistrationByRegistrationId |
| GET | `/heimdall/api/admin/OAuth2AdminController/getOauth2Configurations` | getOauth2Configurations |
| GET | `/heimdall/api/admin/OAuth2AdminController/getOauth2LoginConfigurations` | getOauth2LoginConfigurations |
| GET | `/heimdall/api/admin/OAuth2AdminController/getProviders` | getProviders |
| POST | `/heimdall/api/admin/OAuth2AdminController/insertOauth2ProviderRegistration` | insertOauth2ProviderRegistration |
| POST | `/heimdall/api/admin/OAuth2AdminController/updateOauth2ProviderRegistration` | updateOauth2ProviderRegistration |

### `oauth-2-module-status-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/heimdall/api/admin/Oauth2ModuleStatusController` | getStatus |

### `secrets-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/heimdall/api/admin/SecretsController/createAWSConnectionSecret` | createAWSConnectionSecret |
| POST | `/heimdall/api/admin/SecretsController/createCustomSecret` | createCustomSecret |
| POST | `/heimdall/api/admin/SecretsController/createGitHubAppSecret` | createGitHubAppSecret |
| POST | `/heimdall/api/admin/SecretsController/createGoogleJsonCredentialsSecret` | createGoogleJsonCredentialsSecret |
| POST | `/heimdall/api/admin/SecretsController/createGoogleOauth2Secret` | createGoogleOauth2Secret |
| POST | `/heimdall/api/admin/SecretsController/createOauth2StandardSecret` | createOauth2StandardSecret |
| POST | `/heimdall/api/admin/SecretsController/createSshKeySecret` | createSshKeySecret |
| POST | `/heimdall/api/admin/SecretsController/createTokenSecret` | createTokenSecret |
| POST | `/heimdall/api/admin/SecretsController/createUsernamePasswordSecret` | createUsernamePasswordSecret |
| POST | `/heimdall/api/admin/SecretsController/createX509CertificateSecret` | createX509CertificateSecret |
| DELETE | `/heimdall/api/admin/SecretsController/deleteSecret` | deleteSecret |
| GET | `/heimdall/api/admin/SecretsController/getSecretsByContextCode` | getSecretsByContextCode |

### `security-header-data-completion-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/heimdall/api/users/SecurityHeaderDataCompletionController/complete` | complete |

### `session-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/heimdall/api/users/SessionController/logout` | logout |

### `sessions-admin-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/heimdall/api/admin/SessionsAdminController/getActiveSessionsCount` | getActiveSessionsCount |
| POST | `/heimdall/api/admin/SessionsAdminController/getSessionsPagedList` | getSessionsPagedList |
| POST | `/heimdall/api/admin/SessionsAdminController/revokeSession` | revokeSession |
| POST | `/heimdall/api/admin/SessionsAdminController/revokeUserSessions` | revokeUserSessions |

### `system-messages-admin-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/heimdall/api/admin/SystemMessagesAdminController/getAllSystemMessages` | getAllSystemMessages |

### `system-messages-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/heimdall/api/users/SystemMessagesController/dismissSystemMessage` | dismissSystemMessage |
| GET | `/heimdall/api/users/SystemMessagesController/getMySystemMessages` | getMySystemMessages |

### `token-renew-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/heimdall/api/users/TokenRenewController/renew` | renew |

### `user-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/heimdall/api/users/ActualUserController/changePassword` | changePassword |
| GET | `/heimdall/api/users/ActualUserController/getMyGroups` | getMyGroups |
| GET | `/heimdall/api/users/ActualUserController/me` | getCurrentUser |
| POST | `/heimdall/api/users/ActualUserController/setMyLanguage` | setMyLanguage |

### `user-workflows-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/heimdall/public/UserWorkflowsController/getUserWorkflowsConfig` | getUserWorkflowsConfig |
| POST | `/heimdall/public/UserWorkflowsController/startUserWorkflow` | startUserWorkflow |
| POST | `/heimdall/public/UserWorkflowsController/userChangePasswordWithTicket` | userChangePasswordWithTicket |

### `users-admin-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/heimdall/api/admin/UsersAdminController/changeUserPassword` | changeUserPassword |
| POST | `/heimdall/api/admin/UsersAdminController/deleteGroup` | deleteGroup |
| POST | `/heimdall/api/admin/UsersAdminController/deleteUser` | deleteUser |
| GET | `/heimdall/api/admin/UsersAdminController/findGroupByCode` | findGroupByCode |
| POST | `/heimdall/api/admin/UsersAdminController/findUserByQbe` | findUserByQbe |
| GET | `/heimdall/api/admin/UsersAdminController/findUserByUsername` | findUserByUsername |
| POST | `/heimdall/api/admin/UsersAdminController/findUsersGroupByQbe` | findUsersGroupByQbe |
| GET | `/heimdall/api/admin/UsersAdminController/getAllGroups` | getAllGroups |
| GET | `/heimdall/api/admin/UsersAdminController/getAllUsers` | getAllUsers |
| POST | `/heimdall/api/admin/UsersAdminController/insertGroup` | insertGroup |
| POST | `/heimdall/api/admin/UsersAdminController/insertUser` | insertUser |
| POST | `/heimdall/api/admin/UsersAdminController/updateGroup` | updateGroup |
| POST | `/heimdall/api/admin/UsersAdminController/updateUser` | updateUser |

## tyr.gebo.ai — port 13019 (`tyr-gebo-ai`) — context-path `/tyr`

10 controller(s), 20 endpoint(s):


### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/tyr/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/tyr/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/tyr/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `gebo-modules-config-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/tyr/api/users/GeboModulesConfigController/getAllModules` | getAllModules |
| GET | `/tyr/api/users/GeboModulesConfigController/getModuleInfo` | getModuleInfo |

### `global-internal-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/tyr/api/admin/GlobalInternalTopologyController/getGlobalTopology` | getGlobalTopology |
| POST | `/tyr/api/admin/GlobalInternalTopologyController/refresh` | refresh |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/tyr/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `job-status-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/tyr/api/admin/JobStatusController/getJobStatus` | getJobStatus |
| GET | `/tyr/api/admin/JobStatusController/getJobSummary` | getJobSummary |
| POST | `/tyr/api/admin/JobStatusController/getJobsEntriesForProjectEndpoint` | getJobsEntriesForProjectEndpointJobStatus |

### `llms-usage-admin-level-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/tyr/api/admin/LLMSUsageAdminLevelController/drillDown` | adminDrillDown |
| POST | `/tyr/api/admin/LLMSUsageAdminLevelController/exportExcel` | adminExportExcel |

### `llms-usage-user-level-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/tyr/api/users/LLMSUsageUserLevelController/drillDown` | userDrillDown |
| POST | `/tyr/api/users/LLMSUsageUserLevelController/exportExcel` | userExportExcel |

### `reindexing-frequency-options-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/tyr/api/users/ReindexingFrequencyOptionsController/displayTimeValues` | displayTimeValues |
| GET | `/tyr/api/users/ReindexingFrequencyOptionsController/getAllTimeStructureMetaInfos` | getAllTimeStructureMetaInfos |
| GET | `/tyr/api/users/ReindexingFrequencyOptionsController/getTimeStructureMetaInfo` | getTimeStructureMetaInfo |

### `workflow-participants-enablement-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/tyr/api/users/WorkflowParticipantsEnablementController/enabledSteps` | enabledSteps |

### `workflow-stats-admin-level-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/tyr/api/admin/WorkflowStatsAdminLevelController/drillDown` | workflowDrillDown |

## webdav.gebo.ai — port 13020 (`webdav-gebo-ai`) — context-path `/webdav`

8 controller(s), 29 endpoint(s):


### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/webdav/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/webdav/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/webdav/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/webdav/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/webdav/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/webdav/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/webdav/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/webdav/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/webdav/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/webdav/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/webdav/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |

### `webdav-browsing-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/webdav/api/admin/WebdavBrowsingController/browseWebdavPath` | browseWebdavPath |
| POST | `/webdav/api/admin/WebdavBrowsingController/getWebdavNavigationStatus` | getWebdavNavigationStatus |
| GET | `/webdav/api/admin/WebdavBrowsingController/getWebdavRoots` | getWebdavRoots |

### `webdav-systems-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/webdav/api/admin/WebdavSystemsController/deleteWebdavEndpoint` | deleteWebdavEndpoint |
| POST | `/webdav/api/admin/WebdavSystemsController/deleteWebdavSystem` | deleteWebdavSystem |
| POST | `/webdav/api/admin/WebdavSystemsController/fastWebdavConfig` | fastWebdavConfig |
| GET | `/webdav/api/admin/WebdavSystemsController/findWebdavEndpointsByCode` | findWebdavEndpointsByCode |
| GET | `/webdav/api/admin/WebdavSystemsController/findWebdavEndpointsByProject` | findWebdavEndpointsByProject |
| POST | `/webdav/api/admin/WebdavSystemsController/findWebdavEndpointsByQbe` | findWebdavEndpointsByQbe |
| GET | `/webdav/api/admin/WebdavSystemsController/findWebdavSystemByCode` | findWebdavSystemByCode |
| GET | `/webdav/api/admin/WebdavSystemsController/getWebdavSystemType` | getWebdavSystemTypes |
| GET | `/webdav/api/admin/WebdavSystemsController/getWebdavSystems` | getWebdavSystems |
| POST | `/webdav/api/admin/WebdavSystemsController/insertWebdavEndpoint` | insertWebdavEndpoint |
| POST | `/webdav/api/admin/WebdavSystemsController/insertWebdavSystem` | insertWebdavSystem |
| POST | `/webdav/api/admin/WebdavSystemsController/publishWebdavEndpoint` | publishWebdavEndpoint |
| POST | `/webdav/api/admin/WebdavSystemsController/testWebdavSystem` | testWebdavSystem |
| POST | `/webdav/api/admin/WebdavSystemsController/updateWebdavEndpoint` | updateWebdavEndpoint |
| POST | `/webdav/api/admin/WebdavSystemsController/updateWebdavSystem` | updateWebdavSystem |

## redmine.gebo.ai — port 13021 (`redmine-gebo-ai`) — context-path `/redmine`

9 controller(s), 46 endpoint(s):


### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/redmine/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/redmine/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/redmine/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/redmine/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/redmine/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/redmine/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/redmine/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/redmine/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/redmine/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/redmine/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/redmine/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |

### `redmine-browsing-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/redmine/api/admin/RedmineBrowsingController/browseRedminePath` | browseRedminePath |
| POST | `/redmine/api/admin/RedmineBrowsingController/getRedmineNavigationStatus` | getRedmineNavigationStatus |
| GET | `/redmine/api/admin/RedmineBrowsingController/getRedmineRoots` | getRedmineRoots |

### `redmine-search-service-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/redmine/api/users/RedmineSearchServiceController/aggregate` | restAggregateRedmine |
| POST | `/redmine/api/users/RedmineSearchServiceController/createCustomTemplateParamsMap` | restCreateCustomTemplateParamsMapRedmine |
| POST | `/redmine/api/users/RedmineSearchServiceController/extractRelatedAnalisysReferences` | restExtractRelatedAnalisysReferencesRedmine |
| GET | `/redmine/api/users/RedmineSearchServiceController/findSystemById` | restFindSystemByIdRedmine |
| POST | `/redmine/api/users/RedmineSearchServiceController/findSystemBySearchResult` | restFindSystemBySearchResultRedmine |
| GET | `/redmine/api/users/RedmineSearchServiceController/getCachedCatalogues` | restGetCachedCataloguesRedmine |
| GET | `/redmine/api/users/RedmineSearchServiceController/getCataloguesListSample` | restGetCataloguesListSampleRedmine |
| GET | `/redmine/api/users/RedmineSearchServiceController/getDescription` | restGetDescriptionRedmine |
| GET | `/redmine/api/users/RedmineSearchServiceController/getId` | restGetIdRedmine |
| GET | `/redmine/api/users/RedmineSearchServiceController/getMessagingModuleId` | restGetMessagingModuleIdRedmine |
| GET | `/redmine/api/users/RedmineSearchServiceController/getNativePromptTemplateUseCode` | restGetNativePromptTemplateUseCodeRedmine |
| GET | `/redmine/api/users/RedmineSearchServiceController/getProductId` | restGetProductIdRedmine |
| GET | `/redmine/api/users/RedmineSearchServiceController/getQueriesGenerationPromptUseCode` | restGetQueriesGenerationPromptUseCodeRedmine |
| GET | `/redmine/api/users/RedmineSearchServiceController/getSearchableSystems` | restGetSearchableSystemsRedmine |
| GET | `/redmine/api/users/RedmineSearchServiceController/isEnabled` | restIsEnabledRedmine |
| POST | `/redmine/api/users/RedmineSearchServiceController/nativeSearch` | restNativeSearchRedmine |
| POST | `/redmine/api/users/RedmineSearchServiceController/search` | restSearchRedmine |

### `redmine-systems-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/redmine/api/admin/RedmineSystemsController/deleteRedmineEndpoint` | deleteRedmineEndpoint |
| POST | `/redmine/api/admin/RedmineSystemsController/deleteRedmineSystem` | deleteRedmineSystem |
| POST | `/redmine/api/admin/RedmineSystemsController/fastRedmineConfig` | fastRedmineConfig |
| GET | `/redmine/api/admin/RedmineSystemsController/findRedmineEndpointByCode` | findRedmineEndpointByCode |
| GET | `/redmine/api/admin/RedmineSystemsController/findRedmineEndpointsByProject` | findRedmineEndpointsByProject |
| POST | `/redmine/api/admin/RedmineSystemsController/findRedmineEndpointsByQbe` | findRedmineEndpointsByQbe |
| GET | `/redmine/api/admin/RedmineSystemsController/findRedmineSystemByCode` | findRedmineSystemByCode |
| GET | `/redmine/api/admin/RedmineSystemsController/getRedmineSystemType` | getRedmineSystemType |
| GET | `/redmine/api/admin/RedmineSystemsController/getRedmineSystems` | getRedmineSystems |
| POST | `/redmine/api/admin/RedmineSystemsController/insertRedmineEndpoint` | insertRedmineEndpoint |
| POST | `/redmine/api/admin/RedmineSystemsController/insertRedmineSystem` | insertRedmineSystem |
| POST | `/redmine/api/admin/RedmineSystemsController/publishRedmineEndpoint` | publishRedmineEndpoint |
| POST | `/redmine/api/admin/RedmineSystemsController/testRedmineSystem` | testRedmineSystem |
| POST | `/redmine/api/admin/RedmineSystemsController/updateRedmineEndpoint` | updateRedmineEndpoint |
| POST | `/redmine/api/admin/RedmineSystemsController/updateRedmineSystem` | updateRedmineSystem |

## glpi.gebo.ai — port 13022 (`glpi-gebo-ai`) — context-path `/glpi`

9 controller(s), 46 endpoint(s):


### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/glpi/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/glpi/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/glpi/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/glpi/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/glpi/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/glpi/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/glpi/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `glpi-browsing-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/glpi/api/admin/GlpiBrowsingController/browseGlpiPath` | browseGlpiPath |
| POST | `/glpi/api/admin/GlpiBrowsingController/getGlpiNavigationStatus` | getGlpiNavigationStatus |
| GET | `/glpi/api/admin/GlpiBrowsingController/getGlpiRoots` | getGlpiRoots |

### `glpi-search-service-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/glpi/api/users/GlpiSearchServiceController/aggregate` | restAggregateGlpi |
| POST | `/glpi/api/users/GlpiSearchServiceController/createCustomTemplateParamsMap` | restCreateCustomTemplateParamsMapGlpi |
| POST | `/glpi/api/users/GlpiSearchServiceController/extractRelatedAnalisysReferences` | restExtractRelatedAnalisysReferencesGlpi |
| GET | `/glpi/api/users/GlpiSearchServiceController/findSystemById` | restFindSystemByIdGlpi |
| POST | `/glpi/api/users/GlpiSearchServiceController/findSystemBySearchResult` | restFindSystemBySearchResultGlpi |
| GET | `/glpi/api/users/GlpiSearchServiceController/getCachedCatalogues` | restGetCachedCataloguesGlpi |
| GET | `/glpi/api/users/GlpiSearchServiceController/getCataloguesListSample` | restGetCataloguesListSampleGlpi |
| GET | `/glpi/api/users/GlpiSearchServiceController/getDescription` | restGetDescriptionGlpi |
| GET | `/glpi/api/users/GlpiSearchServiceController/getId` | restGetIdGlpi |
| GET | `/glpi/api/users/GlpiSearchServiceController/getMessagingModuleId` | restGetMessagingModuleIdGlpi |
| GET | `/glpi/api/users/GlpiSearchServiceController/getNativePromptTemplateUseCode` | restGetNativePromptTemplateUseCodeGlpi |
| GET | `/glpi/api/users/GlpiSearchServiceController/getProductId` | restGetProductIdGlpi |
| GET | `/glpi/api/users/GlpiSearchServiceController/getQueriesGenerationPromptUseCode` | restGetQueriesGenerationPromptUseCodeGlpi |
| GET | `/glpi/api/users/GlpiSearchServiceController/getSearchableSystems` | restGetSearchableSystemsGlpi |
| GET | `/glpi/api/users/GlpiSearchServiceController/isEnabled` | restIsEnabledGlpi |
| POST | `/glpi/api/users/GlpiSearchServiceController/nativeSearch` | restNativeSearchGlpi |
| POST | `/glpi/api/users/GlpiSearchServiceController/search` | restSearchGlpi |

### `glpi-systems-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/glpi/api/admin/GlpiSystemsController/deleteGlpiEndpoint` | deleteGlpiEndpoint |
| POST | `/glpi/api/admin/GlpiSystemsController/deleteGlpiSystem` | deleteGlpiSystem |
| POST | `/glpi/api/admin/GlpiSystemsController/fastGlpiConfig` | fastGlpiConfig |
| GET | `/glpi/api/admin/GlpiSystemsController/findGlpiEndpointsByCode` | findGlpiEndpointsByCode |
| GET | `/glpi/api/admin/GlpiSystemsController/findGlpiEndpointsByProject` | findGlpiEndpointsByProject |
| POST | `/glpi/api/admin/GlpiSystemsController/findGlpiEndpointsByQbe` | findGlpiEndpointsByQbe |
| GET | `/glpi/api/admin/GlpiSystemsController/findGlpiSystemByCode` | findGlpiSystemByCode |
| GET | `/glpi/api/admin/GlpiSystemsController/getGlpiSystemType` | getGlpiSystemType |
| GET | `/glpi/api/admin/GlpiSystemsController/getGlpiSystems` | getGlpiSystems |
| POST | `/glpi/api/admin/GlpiSystemsController/insertGlpiEndpoint` | insertGlpiEndpoint |
| POST | `/glpi/api/admin/GlpiSystemsController/insertGlpiSystem` | insertGlpiSystem |
| POST | `/glpi/api/admin/GlpiSystemsController/publishGlpiEndpoint` | publishGlpiEndpoint |
| POST | `/glpi/api/admin/GlpiSystemsController/testGlpiSystem` | testGlpiSystem |
| POST | `/glpi/api/admin/GlpiSystemsController/updateGlpiEndpoint` | updateGlpiEndpoint |
| POST | `/glpi/api/admin/GlpiSystemsController/updateGlpiSystem` | updateGlpiSystem |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/glpi/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/glpi/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/glpi/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/glpi/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |

## openproject.gebo.ai — port 13023 (`openproject-gebo-ai`) — context-path `/openproject`

9 controller(s), 46 endpoint(s):


### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/openproject/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/openproject/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/openproject/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/openproject/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/openproject/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/openproject/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/openproject/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/openproject/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/openproject/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/openproject/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/openproject/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |

### `open-project-browsing-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/openproject/api/admin/OpenProjectBrowsingController/browseOpenProjectPath` | browseOpenProjectPath |
| POST | `/openproject/api/admin/OpenProjectBrowsingController/getOpenProjectNavigationStatus` | getOpenProjectNavigationStatus |
| GET | `/openproject/api/admin/OpenProjectBrowsingController/getOpenProjectRoots` | getOpenProjectRoots |

### `open-project-search-service-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/openproject/api/users/OpenProjectSearchServiceController/aggregate` | restAggregateOpenProject |
| POST | `/openproject/api/users/OpenProjectSearchServiceController/createCustomTemplateParamsMap` | restCreateCustomTemplateParamsMapOpenProject |
| POST | `/openproject/api/users/OpenProjectSearchServiceController/extractRelatedAnalisysReferences` | restExtractRelatedAnalisysReferencesOpenProject |
| GET | `/openproject/api/users/OpenProjectSearchServiceController/findSystemById` | restFindSystemByIdOpenProject |
| POST | `/openproject/api/users/OpenProjectSearchServiceController/findSystemBySearchResult` | restFindSystemBySearchResultOpenProject |
| GET | `/openproject/api/users/OpenProjectSearchServiceController/getCachedCatalogues` | restGetCachedCataloguesOpenProject |
| GET | `/openproject/api/users/OpenProjectSearchServiceController/getCataloguesListSample` | restGetCataloguesListSampleOpenProject |
| GET | `/openproject/api/users/OpenProjectSearchServiceController/getDescription` | restGetDescriptionOpenProject |
| GET | `/openproject/api/users/OpenProjectSearchServiceController/getId` | restGetIdOpenProject |
| GET | `/openproject/api/users/OpenProjectSearchServiceController/getMessagingModuleId` | restGetMessagingModuleIdOpenProject |
| GET | `/openproject/api/users/OpenProjectSearchServiceController/getNativePromptTemplateUseCode` | restGetNativePromptTemplateUseCodeOpenProject |
| GET | `/openproject/api/users/OpenProjectSearchServiceController/getProductId` | restGetProductIdOpenProject |
| GET | `/openproject/api/users/OpenProjectSearchServiceController/getQueriesGenerationPromptUseCode` | restGetQueriesGenerationPromptUseCodeOpenProject |
| GET | `/openproject/api/users/OpenProjectSearchServiceController/getSearchableSystems` | restGetSearchableSystemsOpenProject |
| GET | `/openproject/api/users/OpenProjectSearchServiceController/isEnabled` | restIsEnabledOpenProject |
| POST | `/openproject/api/users/OpenProjectSearchServiceController/nativeSearch` | restNativeSearchOpenProject |
| POST | `/openproject/api/users/OpenProjectSearchServiceController/search` | restSearchOpenProject |

### `open-project-systems-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/openproject/api/admin/OpenProjectSystemsController/deleteOpenProjectEndpoint` | deleteOpenProjectEndpoint |
| POST | `/openproject/api/admin/OpenProjectSystemsController/deleteOpenProjectSystem` | deleteOpenProjectSystem |
| POST | `/openproject/api/admin/OpenProjectSystemsController/fastOpenProjectConfig` | fastOpenProjectConfig |
| GET | `/openproject/api/admin/OpenProjectSystemsController/findOpenProjectEndpointByCode` | findOpenProjectEndpointByCode |
| GET | `/openproject/api/admin/OpenProjectSystemsController/findOpenProjectEndpointsByProject` | findOpenProjectEndpointsByProject |
| POST | `/openproject/api/admin/OpenProjectSystemsController/findOpenProjectEndpointsByQbe` | findOpenProjectEndpointsByQbe |
| GET | `/openproject/api/admin/OpenProjectSystemsController/findOpenProjectSystemByCode` | findOpenProjectSystemByCode |
| GET | `/openproject/api/admin/OpenProjectSystemsController/getOpenProjectSystemType` | getOpenProjectSystemType |
| GET | `/openproject/api/admin/OpenProjectSystemsController/getOpenProjectSystems` | getOpenProjectSystems |
| POST | `/openproject/api/admin/OpenProjectSystemsController/insertOpenProjectEndpoint` | insertOpenProjectEndpoint |
| POST | `/openproject/api/admin/OpenProjectSystemsController/insertOpenProjectSystem` | insertOpenProjectSystem |
| POST | `/openproject/api/admin/OpenProjectSystemsController/publishOpenProjectEndpoint` | publishOpenProjectEndpoint |
| POST | `/openproject/api/admin/OpenProjectSystemsController/testOpenProjectSystem` | testOpenProjectSystem |
| POST | `/openproject/api/admin/OpenProjectSystemsController/updateOpenProjectEndpoint` | updateOpenProjectEndpoint |
| POST | `/openproject/api/admin/OpenProjectSystemsController/updateOpenProjectSystem` | updateOpenProjectSystem |

## zammad.gebo.ai — port 13024 (`zammad-gebo-ai`) — context-path `/zammad`

9 controller(s), 46 endpoint(s):


### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/zammad/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/zammad/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/zammad/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/zammad/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/zammad/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/zammad/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/zammad/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/zammad/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/zammad/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/zammad/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/zammad/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |

### `zammad-browsing-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/zammad/api/admin/ZammadBrowsingController/browseZammadPath` | browseZammadPath |
| POST | `/zammad/api/admin/ZammadBrowsingController/getZammadNavigationStatus` | getZammadNavigationStatus |
| GET | `/zammad/api/admin/ZammadBrowsingController/getZammadRoots` | getZammadRoots |

### `zammad-search-service-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/zammad/api/users/ZammadSearchServiceController/aggregate` | restAggregateZammad |
| POST | `/zammad/api/users/ZammadSearchServiceController/createCustomTemplateParamsMap` | restCreateCustomTemplateParamsMapZammad |
| POST | `/zammad/api/users/ZammadSearchServiceController/extractRelatedAnalisysReferences` | restExtractRelatedAnalisysReferencesZammad |
| GET | `/zammad/api/users/ZammadSearchServiceController/findSystemById` | restFindSystemByIdZammad |
| POST | `/zammad/api/users/ZammadSearchServiceController/findSystemBySearchResult` | restFindSystemBySearchResultZammad |
| GET | `/zammad/api/users/ZammadSearchServiceController/getCachedCatalogues` | restGetCachedCataloguesZammad |
| GET | `/zammad/api/users/ZammadSearchServiceController/getCataloguesListSample` | restGetCataloguesListSampleZammad |
| GET | `/zammad/api/users/ZammadSearchServiceController/getDescription` | restGetDescriptionZammad |
| GET | `/zammad/api/users/ZammadSearchServiceController/getId` | restGetIdZammad |
| GET | `/zammad/api/users/ZammadSearchServiceController/getMessagingModuleId` | restGetMessagingModuleIdZammad |
| GET | `/zammad/api/users/ZammadSearchServiceController/getNativePromptTemplateUseCode` | restGetNativePromptTemplateUseCodeZammad |
| GET | `/zammad/api/users/ZammadSearchServiceController/getProductId` | restGetProductIdZammad |
| GET | `/zammad/api/users/ZammadSearchServiceController/getQueriesGenerationPromptUseCode` | restGetQueriesGenerationPromptUseCodeZammad |
| GET | `/zammad/api/users/ZammadSearchServiceController/getSearchableSystems` | restGetSearchableSystemsZammad |
| GET | `/zammad/api/users/ZammadSearchServiceController/isEnabled` | restIsEnabledZammad |
| POST | `/zammad/api/users/ZammadSearchServiceController/nativeSearch` | restNativeSearchZammad |
| POST | `/zammad/api/users/ZammadSearchServiceController/search` | restSearchZammad |

### `zammad-systems-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/zammad/api/admin/ZammadSystemsController/deleteZammadEndpoint` | deleteZammadEndpoint |
| POST | `/zammad/api/admin/ZammadSystemsController/deleteZammadSystem` | deleteZammadSystem |
| POST | `/zammad/api/admin/ZammadSystemsController/fastZammadConfig` | fastZammadConfig |
| GET | `/zammad/api/admin/ZammadSystemsController/findZammadEndpointByCode` | findZammadEndpointByCode |
| GET | `/zammad/api/admin/ZammadSystemsController/findZammadEndpointsByProject` | findZammadEndpointsByProject |
| POST | `/zammad/api/admin/ZammadSystemsController/findZammadEndpointsByQbe` | findZammadEndpointsByQbe |
| GET | `/zammad/api/admin/ZammadSystemsController/findZammadSystemByCode` | findZammadSystemByCode |
| GET | `/zammad/api/admin/ZammadSystemsController/getZammadSystemType` | getZammadSystemType |
| GET | `/zammad/api/admin/ZammadSystemsController/getZammadSystems` | getZammadSystems |
| POST | `/zammad/api/admin/ZammadSystemsController/insertZammadEndpoint` | insertZammadEndpoint |
| POST | `/zammad/api/admin/ZammadSystemsController/insertZammadSystem` | insertZammadSystem |
| POST | `/zammad/api/admin/ZammadSystemsController/publishZammadEndpoint` | publishZammadEndpoint |
| POST | `/zammad/api/admin/ZammadSystemsController/testZammadSystem` | testZammadSystem |
| POST | `/zammad/api/admin/ZammadSystemsController/updateZammadEndpoint` | updateZammadEndpoint |
| POST | `/zammad/api/admin/ZammadSystemsController/updateZammadSystem` | updateZammadSystem |

## github.gebo.ai — port 13025 (`github-gebo-ai`) — context-path `/github`

11 controller(s), 81 endpoint(s):


### `contents-reset-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/github/api/admin/ContentsResetController/resetContentsIngestion` | resetContentsIngestion |

### `document-content-streamer-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/github/api/users/DocumentContentStreamerController/streamDocumentReference` | streamDocumentReference |
| POST | `/github/api/users/DocumentContentStreamerController/streamSearchResult` | streamSearchResult |

### `gebo-angular-form-group-meta-info-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/github/api/admin/AngularFormGroupController/checkDeletableByGObjectRef` | checkDeletableByGObjectRef |
| POST | `/github/api/admin/AngularFormGroupController/checkDeletableBySimpleGObjectRef` | checkDeletableBySimpleObjectRef |
| GET | `/github/api/admin/AngularFormGroupController/getFormGroupsMetaInfos` | getFormGroupsMetaInfos |

### `generical-publisher-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/github/api/admin/GenericalPublisherController/publishCentralizedEndpoint` | publishCentralizedEndpoint |

### `git-hub-browsing-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/github/api/admin/GitHubBrowsingController/browseGitHubPath` | browseGitHubPath |
| POST | `/github/api/admin/GitHubBrowsingController/getGitHubNavigationStatus` | getGitHubNavigationStatus |
| GET | `/github/api/admin/GitHubBrowsingController/getGitHubRoots` | getGitHubRoots |

### `git-hub-code-search-service-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/github/api/users/GitHubCodeSearchServiceController/aggregate` | restAggregateGitHubCode |
| POST | `/github/api/users/GitHubCodeSearchServiceController/createCustomTemplateParamsMap` | restCreateCustomTemplateParamsMapGitHubCode |
| POST | `/github/api/users/GitHubCodeSearchServiceController/extractRelatedAnalisysReferences` | restExtractRelatedAnalisysReferencesGitHubCode |
| GET | `/github/api/users/GitHubCodeSearchServiceController/findSystemById` | restFindSystemByIdGitHubCode |
| POST | `/github/api/users/GitHubCodeSearchServiceController/findSystemBySearchResult` | restFindSystemBySearchResultGitHubCode |
| GET | `/github/api/users/GitHubCodeSearchServiceController/getCachedCatalogues` | restGetCachedCataloguesGitHubCode |
| GET | `/github/api/users/GitHubCodeSearchServiceController/getCataloguesListSample` | restGetCataloguesListSampleGitHubCode |
| GET | `/github/api/users/GitHubCodeSearchServiceController/getDescription` | restGetDescriptionGitHubCode |
| GET | `/github/api/users/GitHubCodeSearchServiceController/getId` | restGetIdGitHubCode |
| GET | `/github/api/users/GitHubCodeSearchServiceController/getMessagingModuleId` | restGetMessagingModuleIdGitHubCode |
| GET | `/github/api/users/GitHubCodeSearchServiceController/getNativePromptTemplateUseCode` | restGetNativePromptTemplateUseCodeGitHubCode |
| GET | `/github/api/users/GitHubCodeSearchServiceController/getProductId` | restGetProductIdGitHubCode |
| GET | `/github/api/users/GitHubCodeSearchServiceController/getQueriesGenerationPromptUseCode` | restGetQueriesGenerationPromptUseCodeGitHubCode |
| GET | `/github/api/users/GitHubCodeSearchServiceController/getSearchableSystems` | restGetSearchableSystemsGitHubCode |
| GET | `/github/api/users/GitHubCodeSearchServiceController/isEnabled` | restIsEnabledGitHubCode |
| POST | `/github/api/users/GitHubCodeSearchServiceController/nativeSearch` | restNativeSearchGitHubCode |
| POST | `/github/api/users/GitHubCodeSearchServiceController/search` | restSearchGitHubCode |

### `git-hub-discussions-search-service-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/github/api/users/GitHubDiscussionsSearchServiceController/aggregate` | restAggregateGitHubDiscussions |
| POST | `/github/api/users/GitHubDiscussionsSearchServiceController/createCustomTemplateParamsMap` | restCreateCustomTemplateParamsMapGitHubDiscussions |
| POST | `/github/api/users/GitHubDiscussionsSearchServiceController/extractRelatedAnalisysReferences` | restExtractRelatedAnalisysReferencesGitHubDiscussions |
| GET | `/github/api/users/GitHubDiscussionsSearchServiceController/findSystemById` | restFindSystemByIdGitHubDiscussions |
| POST | `/github/api/users/GitHubDiscussionsSearchServiceController/findSystemBySearchResult` | restFindSystemBySearchResultGitHubDiscussions |
| GET | `/github/api/users/GitHubDiscussionsSearchServiceController/getCachedCatalogues` | restGetCachedCataloguesGitHubDiscussions |
| GET | `/github/api/users/GitHubDiscussionsSearchServiceController/getCataloguesListSample` | restGetCataloguesListSampleGitHubDiscussions |
| GET | `/github/api/users/GitHubDiscussionsSearchServiceController/getDescription` | restGetDescriptionGitHubDiscussions |
| GET | `/github/api/users/GitHubDiscussionsSearchServiceController/getId` | restGetIdGitHubDiscussions |
| GET | `/github/api/users/GitHubDiscussionsSearchServiceController/getMessagingModuleId` | restGetMessagingModuleIdGitHubDiscussions |
| GET | `/github/api/users/GitHubDiscussionsSearchServiceController/getNativePromptTemplateUseCode` | restGetNativePromptTemplateUseCodeGitHubDiscussions |
| GET | `/github/api/users/GitHubDiscussionsSearchServiceController/getProductId` | restGetProductIdGitHubDiscussions |
| GET | `/github/api/users/GitHubDiscussionsSearchServiceController/getQueriesGenerationPromptUseCode` | restGetQueriesGenerationPromptUseCodeGitHubDiscussions |
| GET | `/github/api/users/GitHubDiscussionsSearchServiceController/getSearchableSystems` | restGetSearchableSystemsGitHubDiscussions |
| GET | `/github/api/users/GitHubDiscussionsSearchServiceController/isEnabled` | restIsEnabledGitHubDiscussions |
| POST | `/github/api/users/GitHubDiscussionsSearchServiceController/nativeSearch` | restNativeSearchGitHubDiscussions |
| POST | `/github/api/users/GitHubDiscussionsSearchServiceController/search` | restSearchGitHubDiscussions |

### `git-hub-issues-search-service-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/github/api/users/GitHubIssuesSearchServiceController/aggregate` | restAggregateGitHubIssues |
| POST | `/github/api/users/GitHubIssuesSearchServiceController/createCustomTemplateParamsMap` | restCreateCustomTemplateParamsMapGitHubIssues |
| POST | `/github/api/users/GitHubIssuesSearchServiceController/extractRelatedAnalisysReferences` | restExtractRelatedAnalisysReferencesGitHubIssues |
| GET | `/github/api/users/GitHubIssuesSearchServiceController/findSystemById` | restFindSystemByIdGitHubIssues |
| POST | `/github/api/users/GitHubIssuesSearchServiceController/findSystemBySearchResult` | restFindSystemBySearchResultGitHubIssues |
| GET | `/github/api/users/GitHubIssuesSearchServiceController/getCachedCatalogues` | restGetCachedCataloguesGitHubIssues |
| GET | `/github/api/users/GitHubIssuesSearchServiceController/getCataloguesListSample` | restGetCataloguesListSampleGitHubIssues |
| GET | `/github/api/users/GitHubIssuesSearchServiceController/getDescription` | restGetDescriptionGitHubIssues |
| GET | `/github/api/users/GitHubIssuesSearchServiceController/getId` | restGetIdGitHubIssues |
| GET | `/github/api/users/GitHubIssuesSearchServiceController/getMessagingModuleId` | restGetMessagingModuleIdGitHubIssues |
| GET | `/github/api/users/GitHubIssuesSearchServiceController/getNativePromptTemplateUseCode` | restGetNativePromptTemplateUseCodeGitHubIssues |
| GET | `/github/api/users/GitHubIssuesSearchServiceController/getProductId` | restGetProductIdGitHubIssues |
| GET | `/github/api/users/GitHubIssuesSearchServiceController/getQueriesGenerationPromptUseCode` | restGetQueriesGenerationPromptUseCodeGitHubIssues |
| GET | `/github/api/users/GitHubIssuesSearchServiceController/getSearchableSystems` | restGetSearchableSystemsGitHubIssues |
| GET | `/github/api/users/GitHubIssuesSearchServiceController/isEnabled` | restIsEnabledGitHubIssues |
| POST | `/github/api/users/GitHubIssuesSearchServiceController/nativeSearch` | restNativeSearchGitHubIssues |
| POST | `/github/api/users/GitHubIssuesSearchServiceController/search` | restSearchGitHubIssues |

### `git-hub-systems-controller`
| Method | Path | Operation |
|---|---|---|
| POST | `/github/api/admin/GitHubSystemsController/checkGitHubAddress` | checkGitHubAddress |
| POST | `/github/api/admin/GitHubSystemsController/deleteGitHubEndpoint` | deleteGitHubEndpoint |
| POST | `/github/api/admin/GitHubSystemsController/deleteGitHubSystem` | deleteGitHubSystem |
| POST | `/github/api/admin/GitHubSystemsController/fastGitHubConfig` | fastGitHubConfig |
| GET | `/github/api/admin/GitHubSystemsController/findGitHubEndpointByCode` | findGitHubEndpointByCode |
| GET | `/github/api/admin/GitHubSystemsController/findGitHubEndpointsByProject` | findGitHubEndpointsByProject |
| POST | `/github/api/admin/GitHubSystemsController/findGitHubEndpointsByQbe` | findGitHubEndpointsByQbe |
| GET | `/github/api/admin/GitHubSystemsController/findGitHubSystemByCode` | findGitHubSystemByCode |
| GET | `/github/api/admin/GitHubSystemsController/getGitHubSystemType` | getGitHubSystemType |
| GET | `/github/api/admin/GitHubSystemsController/getGitHubSystems` | getGitHubSystems |
| POST | `/github/api/admin/GitHubSystemsController/insertGitHubEndpoint` | insertGitHubEndpoint |
| POST | `/github/api/admin/GitHubSystemsController/insertGitHubSystem` | insertGitHubSystem |
| POST | `/github/api/admin/GitHubSystemsController/publishGitHubEndpoint` | publishGitHubEndpoint |
| POST | `/github/api/admin/GitHubSystemsController/testGitHubSystem` | testGitHubSystem |
| POST | `/github/api/admin/GitHubSystemsController/updateGitHubEndpoint` | updateGitHubEndpoint |
| POST | `/github/api/admin/GitHubSystemsController/updateGitHubSystem` | updateGitHubSystem |

### `internal-messaging-topology-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/github/api/admin/InternalMessagingTopologyController/getLocalTopology` | getLocalTopology |

### `job-launcher-controller`
| Method | Path | Operation |
|---|---|---|
| GET | `/github/api/admin/JobLauncherController/abortJob` | abortJob |
| POST | `/github/api/admin/JobLauncherController/createJob` | createJob |
| POST | `/github/api/admin/JobLauncherController/getHasRunningJobs` | getHasRunningJobs |
