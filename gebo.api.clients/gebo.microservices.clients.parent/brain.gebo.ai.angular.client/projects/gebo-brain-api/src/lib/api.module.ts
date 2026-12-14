import { NgModule, ModuleWithProviders, SkipSelf, Optional } from '@angular/core';
import { Configuration } from './configuration';
import { HttpClient } from '@angular/common/http';


import { A2AClientConfigControllerService } from './api/a2AClientConfigController.service';
import { ActionRequestsAdminControllerService } from './api/actionRequestsAdminController.service';
import { ActionRequestsControllerService } from './api/actionRequestsController.service';
import { AgenticChatDefaultNetworksAdminControllerService } from './api/agenticChatDefaultNetworksAdminController.service';
import { AnthropicChatModelsConfigurationControllerService } from './api/anthropicChatModelsConfigurationController.service';
import { BedrockChatModelsConfigurationControllerService } from './api/bedrockChatModelsConfigurationController.service';
import { BedrockEmbeddingModelsConfigurationControllerService } from './api/bedrockEmbeddingModelsConfigurationController.service';
import { BedrockImageModelsConfigurationControllerService } from './api/bedrockImageModelsConfigurationController.service';
import { BedrockRankerModelsConfigurationControllerService } from './api/bedrockRankerModelsConfigurationController.service';
import { BedrockTextToSpeechModelsConfigurationControllerService } from './api/bedrockTextToSpeechModelsConfigurationController.service';
import { BedrockTranscriptModelsConfigurationControllerService } from './api/bedrockTranscriptModelsConfigurationController.service';
import { BraveSearchConfigurationControllerService } from './api/braveSearchConfigurationController.service';
import { BuildSystemsControllerService } from './api/buildSystemsController.service';
import { ChatModelsControllerService } from './api/chatModelsController.service';
import { ChatModelsLookupControllerService } from './api/chatModelsLookupController.service';
import { CompanySystemsControllerService } from './api/companySystemsController.service';
import { ContentMetaInfosControllerService } from './api/contentMetaInfosController.service';
import { ContentsResetControllerService } from './api/contentsResetController.service';
import { DataFlowMetaInfoControllerService } from './api/dataFlowMetaInfoController.service';
import { DecisionModelsControllerService } from './api/decisionModelsController.service';
import { DeepseekChatModelsConfigurationControllerService } from './api/deepseekChatModelsConfigurationController.service';
import { DocumentContentStreamerControllerService } from './api/documentContentStreamerController.service';
import { EmbeddingModelsControllersService } from './api/embeddingModelsControllers.service';
import { FunctionsLookupControllerService } from './api/functionsLookupController.service';
import { GeboA2AServerAdminControllerService } from './api/geboA2AServerAdminController.service';
import { GeboAdminChatPipelinesToolingControllerService } from './api/geboAdminChatPipelinesToolingController.service';
import { GeboAdminChatProfilesConfigurationControllerService } from './api/geboAdminChatProfilesConfigurationController.service';
import { GeboAdminChatRulesControllerService } from './api/geboAdminChatRulesController.service';
import { GeboAdminPromptUseInfoControllerService } from './api/geboAdminPromptUseInfoController.service';
import { GeboAdminPromptsControllerService } from './api/geboAdminPromptsController.service';
import { GeboAdminRagAutotuneControllerService } from './api/geboAdminRagAutotuneController.service';
import { GeboAgentAdminControllerService } from './api/geboAgentAdminController.service';
import { GeboAgentsNetworkAdminControllerService } from './api/geboAgentsNetworkAdminController.service';
import { GeboAngularFormGroupMetaInfoControllerService } from './api/geboAngularFormGroupMetaInfoController.service';
import { GeboChatControllerService } from './api/geboChatController.service';
import { GeboChatLibrariesControllerService } from './api/geboChatLibrariesController.service';
import { GeboChatPipelinesControllerService } from './api/geboChatPipelinesController.service';
import { GeboChatProfileLookupControllerService } from './api/geboChatProfileLookupController.service';
import { GeboChatRulesControllerService } from './api/geboChatRulesController.service';
import { GeboDeepSearchAdminControllerService } from './api/geboDeepSearchAdminController.service';
import { GeboDeepSearchControllerService } from './api/geboDeepSearchController.service';
import { GeboFastChatProfileStatusControllerService } from './api/geboFastChatProfileStatusController.service';
import { GeboFastKnowledgeBaseSetupControllerService } from './api/geboFastKnowledgeBaseSetupController.service';
import { GeboFastLlmsSetupControllerService } from './api/geboFastLlmsSetupController.service';
import { GeboFastVectorStoreSetupControllerService } from './api/geboFastVectorStoreSetupController.service';
import { GeboLlmGeneratedResourceControllerService } from './api/geboLlmGeneratedResourceController.service';
import { GeboMcpServerAdminControllerService } from './api/geboMcpServerAdminController.service';
import { GeboMcpServerUserControllerService } from './api/geboMcpServerUserController.service';
import { GeboNeo4jModuleSetupControllerService } from './api/geboNeo4jModuleSetupController.service';
import { GeboRagChatControllerService } from './api/geboRagChatController.service';
import { GeboTextToSpeechControllerService } from './api/geboTextToSpeechController.service';
import { GeboTranscriptControllerService } from './api/geboTranscriptController.service';
import { GeboUserChatUploadsControllerService } from './api/geboUserChatUploadsController.service';
import { GeboUserChatsControllerService } from './api/geboUserChatsController.service';
import { GeboUserKnowledgeBaseSemanticSearchControllerService } from './api/geboUserKnowledgeBaseSemanticSearchController.service';
import { GenericOpenAiDecisionModelsConfigurationControllerService } from './api/genericOpenAiDecisionModelsConfigurationController.service';
import { GenericOpenAiRankerModelsConfigurationControllerService } from './api/genericOpenAiRankerModelsConfigurationController.service';
import { GenericOpenAiapiChatModelsConfigurationControllerService } from './api/genericOpenAiapiChatModelsConfigurationController.service';
import { GenericOpenAiapiEmbeddingModelsConfigurationControllerService } from './api/genericOpenAiapiEmbeddingModelsConfigurationController.service';
import { GenericOpenAiapiImageModelsConfigurationControllerService } from './api/genericOpenAiapiImageModelsConfigurationController.service';
import { GenericOpenAiapiTextToSpeechModelsConfigurationControllerService } from './api/genericOpenAiapiTextToSpeechModelsConfigurationController.service';
import { GenericOpenAiapiTranscriptModelsConfigurationControllerService } from './api/genericOpenAiapiTranscriptModelsConfigurationController.service';
import { GenericalPublisherControllerService } from './api/genericalPublisherController.service';
import { GoogleSearchConfigurationControllerService } from './api/googleSearchConfigurationController.service';
import { GoogleSearchControllerService } from './api/googleSearchController.service';
import { GoogleVertexChatModelsConfigurationControllerService } from './api/googleVertexChatModelsConfigurationController.service';
import { GoogleVertexEmbeddingModelsConfigurationControllerService } from './api/googleVertexEmbeddingModelsConfigurationController.service';
import { HumanInTheLoopRequestsControllerService } from './api/humanInTheLoopRequestsController.service';
import { ImageModelsControllerService } from './api/imageModelsController.service';
import { IngestionFileTypesLibraryControllerService } from './api/ingestionFileTypesLibraryController.service';
import { InternalMessagingTopologyControllerService } from './api/internalMessagingTopologyController.service';
import { JinferChatModelsConfigurationControllerService } from './api/jinferChatModelsConfigurationController.service';
import { JinferDecisionModelsConfigurationControllerService } from './api/jinferDecisionModelsConfigurationController.service';
import { JinferEmbeddingModelsConfigurationControllerService } from './api/jinferEmbeddingModelsConfigurationController.service';
import { JinferModelsHubControllerService } from './api/jinferModelsHubController.service';
import { JinferRankerModelsConfigurationControllerService } from './api/jinferRankerModelsConfigurationController.service';
import { JinferTextToSpeechModelsConfigurationControllerService } from './api/jinferTextToSpeechModelsConfigurationController.service';
import { JinferTranscriptModelsConfigurationControllerService } from './api/jinferTranscriptModelsConfigurationController.service';
import { JobLauncherControllerService } from './api/jobLauncherController.service';
import { KnowledgeBaseControllerService } from './api/knowledgeBaseController.service';
import { LanguageResourcesControllerService } from './api/languageResourcesController.service';
import { LogViewControllerService } from './api/logViewController.service';
import { McpClientConfigControllerService } from './api/mcpClientConfigController.service';
import { MistralAiChatModelsConfigurationControllerService } from './api/mistralAiChatModelsConfigurationController.service';
import { MistralAiEmbeddingModelsConfigurationControllerService } from './api/mistralAiEmbeddingModelsConfigurationController.service';
import { NestdaddySearchConfigurationControllerService } from './api/nestdaddySearchConfigurationController.service';
import { NetworkOfAgentsConditionEventsControllerService } from './api/networkOfAgentsConditionEventsController.service';
import { OllamaChatModelsConfigurationControllerService } from './api/ollamaChatModelsConfigurationController.service';
import { OllamaDecisionModelsConfigurationControllerService } from './api/ollamaDecisionModelsConfigurationController.service';
import { OllamaEmbeddingModelsConfigurationControllerService } from './api/ollamaEmbeddingModelsConfigurationController.service';
import { OnnxTransformersEmbeddingModelsConfigurationControllerService } from './api/onnxTransformersEmbeddingModelsConfigurationController.service';
import { OpenAiChatModelsConfigurationControllerService } from './api/openAiChatModelsConfigurationController.service';
import { OpenAiDecisionModelsConfigurationControllerService } from './api/openAiDecisionModelsConfigurationController.service';
import { OpenAiEmbeddingModelsConfigurationControllerService } from './api/openAiEmbeddingModelsConfigurationController.service';
import { OpenAiImageModelsConfigurationControllerService } from './api/openAiImageModelsConfigurationController.service';
import { OpenAiTextToSpeechModelsConfigurationControllerService } from './api/openAiTextToSpeechModelsConfigurationController.service';
import { OpenAiTranscriptModelsConfigurationControllerService } from './api/openAiTranscriptModelsConfigurationController.service';
import { OpenApiServiceConfigControllerService } from './api/openApiServiceConfigController.service';
import { ProjectsControllerService } from './api/projectsController.service';
import { PromptTemplatesControllerService } from './api/promptTemplatesController.service';
import { ProviderDealsControllerService } from './api/providerDealsController.service';
import { RankerModelsControllerService } from './api/rankerModelsController.service';
import { SearxngSearchConfigurationControllerService } from './api/searxngSearchConfigurationController.service';
import { SerpapiSearchConfigurationControllerService } from './api/serpapiSearchConfigurationController.service';
import { SoapServiceConfigControllerService } from './api/soapServiceConfigController.service';
import { TavilySearchConfigurationControllerService } from './api/tavilySearchConfigurationController.service';
import { TextToSpeechModelsControllerService } from './api/textToSpeechModelsController.service';
import { TranscriptModelsControllerService } from './api/transcriptModelsController.service';
import { UiTextResourcesControllerService } from './api/uiTextResourcesController.service';
import { UserKnowledgeBaseBrowsingControllerService } from './api/userKnowledgeBaseBrowsingController.service';
import { WaitingConditionsAdminControllerService } from './api/waitingConditionsAdminController.service';
import { WaitingConditionsControllerService } from './api/waitingConditionsController.service';

@NgModule({
  imports:      [],
  declarations: [],
  exports:      [],
  providers: [
    A2AClientConfigControllerService,
    ActionRequestsAdminControllerService,
    ActionRequestsControllerService,
    AgenticChatDefaultNetworksAdminControllerService,
    AnthropicChatModelsConfigurationControllerService,
    BedrockChatModelsConfigurationControllerService,
    BedrockEmbeddingModelsConfigurationControllerService,
    BedrockImageModelsConfigurationControllerService,
    BedrockRankerModelsConfigurationControllerService,
    BedrockTextToSpeechModelsConfigurationControllerService,
    BedrockTranscriptModelsConfigurationControllerService,
    BraveSearchConfigurationControllerService,
    BuildSystemsControllerService,
    ChatModelsControllerService,
    ChatModelsLookupControllerService,
    CompanySystemsControllerService,
    ContentMetaInfosControllerService,
    ContentsResetControllerService,
    DataFlowMetaInfoControllerService,
    DecisionModelsControllerService,
    DeepseekChatModelsConfigurationControllerService,
    DocumentContentStreamerControllerService,
    EmbeddingModelsControllersService,
    FunctionsLookupControllerService,
    GeboA2AServerAdminControllerService,
    GeboAdminChatPipelinesToolingControllerService,
    GeboAdminChatProfilesConfigurationControllerService,
    GeboAdminChatRulesControllerService,
    GeboAdminPromptUseInfoControllerService,
    GeboAdminPromptsControllerService,
    GeboAdminRagAutotuneControllerService,
    GeboAgentAdminControllerService,
    GeboAgentsNetworkAdminControllerService,
    GeboAngularFormGroupMetaInfoControllerService,
    GeboChatControllerService,
    GeboChatLibrariesControllerService,
    GeboChatPipelinesControllerService,
    GeboChatProfileLookupControllerService,
    GeboChatRulesControllerService,
    GeboDeepSearchAdminControllerService,
    GeboDeepSearchControllerService,
    GeboFastChatProfileStatusControllerService,
    GeboFastKnowledgeBaseSetupControllerService,
    GeboFastLlmsSetupControllerService,
    GeboFastVectorStoreSetupControllerService,
    GeboLlmGeneratedResourceControllerService,
    GeboMcpServerAdminControllerService,
    GeboMcpServerUserControllerService,
    GeboNeo4jModuleSetupControllerService,
    GeboRagChatControllerService,
    GeboTextToSpeechControllerService,
    GeboTranscriptControllerService,
    GeboUserChatUploadsControllerService,
    GeboUserChatsControllerService,
    GeboUserKnowledgeBaseSemanticSearchControllerService,
    GenericOpenAiDecisionModelsConfigurationControllerService,
    GenericOpenAiRankerModelsConfigurationControllerService,
    GenericOpenAiapiChatModelsConfigurationControllerService,
    GenericOpenAiapiEmbeddingModelsConfigurationControllerService,
    GenericOpenAiapiImageModelsConfigurationControllerService,
    GenericOpenAiapiTextToSpeechModelsConfigurationControllerService,
    GenericOpenAiapiTranscriptModelsConfigurationControllerService,
    GenericalPublisherControllerService,
    GoogleSearchConfigurationControllerService,
    GoogleSearchControllerService,
    GoogleVertexChatModelsConfigurationControllerService,
    GoogleVertexEmbeddingModelsConfigurationControllerService,
    HumanInTheLoopRequestsControllerService,
    ImageModelsControllerService,
    IngestionFileTypesLibraryControllerService,
    InternalMessagingTopologyControllerService,
    JinferChatModelsConfigurationControllerService,
    JinferDecisionModelsConfigurationControllerService,
    JinferEmbeddingModelsConfigurationControllerService,
    JinferModelsHubControllerService,
    JinferRankerModelsConfigurationControllerService,
    JinferTextToSpeechModelsConfigurationControllerService,
    JinferTranscriptModelsConfigurationControllerService,
    JobLauncherControllerService,
    KnowledgeBaseControllerService,
    LanguageResourcesControllerService,
    LogViewControllerService,
    McpClientConfigControllerService,
    MistralAiChatModelsConfigurationControllerService,
    MistralAiEmbeddingModelsConfigurationControllerService,
    NestdaddySearchConfigurationControllerService,
    NetworkOfAgentsConditionEventsControllerService,
    OllamaChatModelsConfigurationControllerService,
    OllamaDecisionModelsConfigurationControllerService,
    OllamaEmbeddingModelsConfigurationControllerService,
    OnnxTransformersEmbeddingModelsConfigurationControllerService,
    OpenAiChatModelsConfigurationControllerService,
    OpenAiDecisionModelsConfigurationControllerService,
    OpenAiEmbeddingModelsConfigurationControllerService,
    OpenAiImageModelsConfigurationControllerService,
    OpenAiTextToSpeechModelsConfigurationControllerService,
    OpenAiTranscriptModelsConfigurationControllerService,
    OpenApiServiceConfigControllerService,
    ProjectsControllerService,
    PromptTemplatesControllerService,
    ProviderDealsControllerService,
    RankerModelsControllerService,
    SearxngSearchConfigurationControllerService,
    SerpapiSearchConfigurationControllerService,
    SoapServiceConfigControllerService,
    TavilySearchConfigurationControllerService,
    TextToSpeechModelsControllerService,
    TranscriptModelsControllerService,
    UiTextResourcesControllerService,
    UserKnowledgeBaseBrowsingControllerService,
    WaitingConditionsAdminControllerService,
    WaitingConditionsControllerService ]
})
export class ApiModule {
    public static forRoot(configurationFactory: () => Configuration): ModuleWithProviders<ApiModule> {
        return {
            ngModule: ApiModule,
            providers: [ { provide: Configuration, useFactory: configurationFactory } ]
        };
    }

    constructor( @Optional() @SkipSelf() parentModule: ApiModule,
                 @Optional() http: HttpClient) {
        if (parentModule) {
            throw new Error('ApiModule is already loaded. Import in your base AppModule only.');
        }
        if (!http) {
            throw new Error('You need to import the HttpClientModule in your AppModule! \n' +
            'See also https://github.com/angular/angular/issues/20575');
        }
    }
}
