import { NgModule, ModuleWithProviders, SkipSelf, Optional } from '@angular/core';
import { Configuration } from './configuration';
import { HttpClient } from '@angular/common/http';


import { A2AClientConfigControllerService } from './api/a2AClientConfigController.service';
import { AclEntriesControllerService } from './api/aclEntriesController.service';
import { ActionRequestsAdminControllerService } from './api/actionRequestsAdminController.service';
import { ActionRequestsControllerService } from './api/actionRequestsController.service';
import { AgenticChatDefaultNetworksAdminControllerService } from './api/agenticChatDefaultNetworksAdminController.service';
import { AnthropicChatModelsConfigurationControllerService } from './api/anthropicChatModelsConfigurationController.service';
import { AuthControllerService } from './api/authController.service';
import { AuthProvidersControllerService } from './api/authProvidersController.service';
import { AwsS3BrowsingControllerService } from './api/awsS3BrowsingController.service';
import { AwsS3SystemsControllerService } from './api/awsS3SystemsController.service';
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
import { ClientsTopologyProviderControllerService } from './api/clientsTopologyProviderController.service';
import { CompanySystemsControllerService } from './api/companySystemsController.service';
import { ConfluenceBrowsingControllerService } from './api/confluenceBrowsingController.service';
import { ConfluenceSearchServiceControllerService } from './api/confluenceSearchServiceController.service';
import { ConfluenceSystemsControllerService } from './api/confluenceSystemsController.service';
import { ContentMetaInfosControllerService } from './api/contentMetaInfosController.service';
import { ContentsResetControllerService } from './api/contentsResetController.service';
import { DataFlowMetaInfoControllerService } from './api/dataFlowMetaInfoController.service';
import { DecisionModelsControllerService } from './api/decisionModelsController.service';
import { DeepseekChatModelsConfigurationControllerService } from './api/deepseekChatModelsConfigurationController.service';
import { DocumentContentStreamerControllerService } from './api/documentContentStreamerController.service';
import { EmbeddingModelsControllersService } from './api/embeddingModelsControllers.service';
import { FileSystemSharesSettingControllerService } from './api/fileSystemSharesSettingController.service';
import { FileSystemsBrowsingControllerService } from './api/fileSystemsBrowsingController.service';
import { FileSystemsControllerService } from './api/fileSystemsController.service';
import { FileUploadControllerService } from './api/fileUploadController.service';
import { FileUploadsControllerService } from './api/fileUploadsController.service';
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
import { GeboCoreAnalisysControllerService } from './api/geboCoreAnalisysController.service';
import { GeboDeepSearchAdminControllerService } from './api/geboDeepSearchAdminController.service';
import { GeboDeepSearchControllerService } from './api/geboDeepSearchController.service';
import { GeboFastChatProfileStatusControllerService } from './api/geboFastChatProfileStatusController.service';
import { GeboFastInstallationSetupControllerService } from './api/geboFastInstallationSetupController.service';
import { GeboFastKnowledgeBaseSetupControllerService } from './api/geboFastKnowledgeBaseSetupController.service';
import { GeboFastLlmsSetupControllerService } from './api/geboFastLlmsSetupController.service';
import { GeboFastVectorStoreSetupControllerService } from './api/geboFastVectorStoreSetupController.service';
import { GeboFastWorkFolderSetupControllerService } from './api/geboFastWorkFolderSetupController.service';
import { GeboLlmGeneratedResourceControllerService } from './api/geboLlmGeneratedResourceController.service';
import { GeboMcpServerAdminControllerService } from './api/geboMcpServerAdminController.service';
import { GeboMcpServerUserControllerService } from './api/geboMcpServerUserController.service';
import { GeboModulesConfigControllerService } from './api/geboModulesConfigController.service';
import { GeboNeo4jModuleSetupControllerService } from './api/geboNeo4jModuleSetupController.service';
import { GeboRagChatControllerService } from './api/geboRagChatController.service';
import { GeboTextToSpeechControllerService } from './api/geboTextToSpeechController.service';
import { GeboTranscriptControllerService } from './api/geboTranscriptController.service';
import { GeboUserChatUploadsControllerService } from './api/geboUserChatUploadsController.service';
import { GeboUserChatsControllerService } from './api/geboUserChatsController.service';
import { GeboUserKnowledgeBaseSemanticSearchControllerService } from './api/geboUserKnowledgeBaseSemanticSearchController.service';
import { GeneratedAdminApiKeyControllerService } from './api/generatedAdminApiKeyController.service';
import { GeneratedUserApiKeyControllerService } from './api/generatedUserApiKeyController.service';
import { GenericOpenAiDecisionModelsConfigurationControllerService } from './api/genericOpenAiDecisionModelsConfigurationController.service';
import { GenericOpenAiRankerModelsConfigurationControllerService } from './api/genericOpenAiRankerModelsConfigurationController.service';
import { GenericOpenAiapiChatModelsConfigurationControllerService } from './api/genericOpenAiapiChatModelsConfigurationController.service';
import { GenericOpenAiapiEmbeddingModelsConfigurationControllerService } from './api/genericOpenAiapiEmbeddingModelsConfigurationController.service';
import { GenericOpenAiapiImageModelsConfigurationControllerService } from './api/genericOpenAiapiImageModelsConfigurationController.service';
import { GenericOpenAiapiTextToSpeechModelsConfigurationControllerService } from './api/genericOpenAiapiTextToSpeechModelsConfigurationController.service';
import { GenericOpenAiapiTranscriptModelsConfigurationControllerService } from './api/genericOpenAiapiTranscriptModelsConfigurationController.service';
import { GenericalPublisherControllerService } from './api/genericalPublisherController.service';
import { GitHubBrowsingControllerService } from './api/gitHubBrowsingController.service';
import { GitHubCodeSearchServiceControllerService } from './api/gitHubCodeSearchServiceController.service';
import { GitHubDiscussionsSearchServiceControllerService } from './api/gitHubDiscussionsSearchServiceController.service';
import { GitHubIssuesSearchServiceControllerService } from './api/gitHubIssuesSearchServiceController.service';
import { GitHubSystemsControllerService } from './api/gitHubSystemsController.service';
import { GitSystemsControllerService } from './api/gitSystemsController.service';
import { GlpiBrowsingControllerService } from './api/glpiBrowsingController.service';
import { GlpiSearchServiceControllerService } from './api/glpiSearchServiceController.service';
import { GlpiSystemsControllerService } from './api/glpiSystemsController.service';
import { GoogleDriveBrowsingControllerService } from './api/googleDriveBrowsingController.service';
import { GoogleDriveSearchServiceControllerService } from './api/googleDriveSearchServiceController.service';
import { GoogleDriveSystemsControllerService } from './api/googleDriveSystemsController.service';
import { GoogleSearchConfigurationControllerService } from './api/googleSearchConfigurationController.service';
import { GoogleSearchControllerService } from './api/googleSearchController.service';
import { GoogleVertexChatModelsConfigurationControllerService } from './api/googleVertexChatModelsConfigurationController.service';
import { GoogleVertexEmbeddingModelsConfigurationControllerService } from './api/googleVertexEmbeddingModelsConfigurationController.service';
import { GoogleWorkspaceAccessHandshakeControllerService } from './api/googleWorkspaceAccessHandshakeController.service';
import { GraphRagConfigurationControllerService } from './api/graphRagConfigurationController.service';
import { HumanInTheLoopRequestsControllerService } from './api/humanInTheLoopRequestsController.service';
import { ImageModelsControllerService } from './api/imageModelsController.service';
import { IngestionFileTypesLibraryControllerService } from './api/ingestionFileTypesLibraryController.service';
import { IntegrationInputControllerService } from './api/integrationInputController.service';
import { IntegrationSystemsControllerService } from './api/integrationSystemsController.service';
import { JinferChatModelsConfigurationControllerService } from './api/jinferChatModelsConfigurationController.service';
import { JinferDecisionModelsConfigurationControllerService } from './api/jinferDecisionModelsConfigurationController.service';
import { JinferEmbeddingModelsConfigurationControllerService } from './api/jinferEmbeddingModelsConfigurationController.service';
import { JinferModelsHubControllerService } from './api/jinferModelsHubController.service';
import { JinferRankerModelsConfigurationControllerService } from './api/jinferRankerModelsConfigurationController.service';
import { JinferTextToSpeechModelsConfigurationControllerService } from './api/jinferTextToSpeechModelsConfigurationController.service';
import { JinferTranscriptModelsConfigurationControllerService } from './api/jinferTranscriptModelsConfigurationController.service';
import { JiraBrowsingControllerService } from './api/jiraBrowsingController.service';
import { JiraSearchServiceControllerService } from './api/jiraSearchServiceController.service';
import { JiraSystemsControllerService } from './api/jiraSystemsController.service';
import { JobLauncherControllerService } from './api/jobLauncherController.service';
import { JobStatusControllerService } from './api/jobStatusController.service';
import { KnowledgeBaseControllerService } from './api/knowledgeBaseController.service';
import { LanguageResourcesControllerService } from './api/languageResourcesController.service';
import { LlmsUsageAdminLevelControllerService } from './api/llmsUsageAdminLevelController.service';
import { LlmsUsageUserLevelControllerService } from './api/llmsUsageUserLevelController.service';
import { LogViewControllerService } from './api/logViewController.service';
import { McpClientBrowsingControllerService } from './api/mcpClientBrowsingController.service';
import { McpClientConfigControllerService } from './api/mcpClientConfigController.service';
import { McpClientSystemsControllerService } from './api/mcpClientSystemsController.service';
import { MistralAiChatModelsConfigurationControllerService } from './api/mistralAiChatModelsConfigurationController.service';
import { MistralAiEmbeddingModelsConfigurationControllerService } from './api/mistralAiEmbeddingModelsConfigurationController.service';
import { NestdaddySearchConfigurationControllerService } from './api/nestdaddySearchConfigurationController.service';
import { NetworkOfAgentsConditionEventsControllerService } from './api/networkOfAgentsConditionEventsController.service';
import { OAuth2AdminControllerService } from './api/oAuth2AdminController.service';
import { Oauth2ModuleStatusControllerService } from './api/oauth2ModuleStatusController.service';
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
import { OpenProjectBrowsingControllerService } from './api/openProjectBrowsingController.service';
import { OpenProjectSearchServiceControllerService } from './api/openProjectSearchServiceController.service';
import { OpenProjectSystemsControllerService } from './api/openProjectSystemsController.service';
import { ProjectsControllerService } from './api/projectsController.service';
import { PromptTemplatesControllerService } from './api/promptTemplatesController.service';
import { ProviderDealsControllerService } from './api/providerDealsController.service';
import { RankerModelsControllerService } from './api/rankerModelsController.service';
import { RedmineBrowsingControllerService } from './api/redmineBrowsingController.service';
import { RedmineSearchServiceControllerService } from './api/redmineSearchServiceController.service';
import { RedmineSystemsControllerService } from './api/redmineSystemsController.service';
import { ReindexingFrequencyOptionsControllerService } from './api/reindexingFrequencyOptionsController.service';
import { SearxngSearchConfigurationControllerService } from './api/searxngSearchConfigurationController.service';
import { SecretsControllerService } from './api/secretsController.service';
import { SecurityHeaderDataCompletionControllerService } from './api/securityHeaderDataCompletionController.service';
import { SerpapiSearchConfigurationControllerService } from './api/serpapiSearchConfigurationController.service';
import { SessionControllerService } from './api/sessionController.service';
import { SessionsAdminControllerService } from './api/sessionsAdminController.service';
import { SharePointSearchServiceControllerService } from './api/sharePointSearchServiceController.service';
import { SharepointBrowsingControllerService } from './api/sharepointBrowsingController.service';
import { SharepointSystemsControllerService } from './api/sharepointSystemsController.service';
import { SoapServiceConfigControllerService } from './api/soapServiceConfigController.service';
import { SystemMessagesAdminControllerService } from './api/systemMessagesAdminController.service';
import { NotificationsAdminControllerService } from './api/notificationsAdminController.service';
import { NotificationsControllerService } from './api/notificationsController.service';
import { SystemMessagesControllerService } from './api/systemMessagesController.service';
import { TavilySearchConfigurationControllerService } from './api/tavilySearchConfigurationController.service';
import { TextToSpeechModelsControllerService } from './api/textToSpeechModelsController.service';
import { TokenRenewControllerService } from './api/tokenRenewController.service';
import { TranscriptModelsControllerService } from './api/transcriptModelsController.service';
import { UiTextResourcesControllerService } from './api/uiTextResourcesController.service';
import { UploadsBrowsingControllerService } from './api/uploadsBrowsingController.service';
import { UserControllerService } from './api/userController.service';
import { UserKnowledgeBaseBrowsingControllerService } from './api/userKnowledgeBaseBrowsingController.service';
import { UserWorkflowsControllerService } from './api/userWorkflowsController.service';
import { UsersAdminControllerService } from './api/usersAdminController.service';
import { UserspaceControllerService } from './api/userspaceController.service';
import { UserspaceUploadControllerService } from './api/userspaceUploadController.service';
import { WaitingConditionsAdminControllerService } from './api/waitingConditionsAdminController.service';
import { WaitingConditionsControllerService } from './api/waitingConditionsController.service';
import { WebdavBrowsingControllerService } from './api/webdavBrowsingController.service';
import { WebdavSystemsControllerService } from './api/webdavSystemsController.service';
import { WorkflowStatsAdminLevelControllerService } from './api/workflowStatsAdminLevelController.service';
import { ZammadBrowsingControllerService } from './api/zammadBrowsingController.service';
import { ZammadSearchServiceControllerService } from './api/zammadSearchServiceController.service';
import { ZammadSystemsControllerService } from './api/zammadSystemsController.service';

@NgModule({
  imports:      [],
  declarations: [],
  exports:      [],
  providers: [
    A2AClientConfigControllerService,
    AclEntriesControllerService,
    ActionRequestsAdminControllerService,
    ActionRequestsControllerService,
    AgenticChatDefaultNetworksAdminControllerService,
    AnthropicChatModelsConfigurationControllerService,
    AuthControllerService,
    AuthProvidersControllerService,
    AwsS3BrowsingControllerService,
    AwsS3SystemsControllerService,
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
    ClientsTopologyProviderControllerService,
    CompanySystemsControllerService,
    ConfluenceBrowsingControllerService,
    ConfluenceSearchServiceControllerService,
    ConfluenceSystemsControllerService,
    ContentMetaInfosControllerService,
    ContentsResetControllerService,
    DataFlowMetaInfoControllerService,
    DecisionModelsControllerService,
    DeepseekChatModelsConfigurationControllerService,
    DocumentContentStreamerControllerService,
    EmbeddingModelsControllersService,
    FileSystemSharesSettingControllerService,
    FileSystemsBrowsingControllerService,
    FileSystemsControllerService,
    FileUploadControllerService,
    FileUploadsControllerService,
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
    GeboCoreAnalisysControllerService,
    GeboDeepSearchAdminControllerService,
    GeboDeepSearchControllerService,
    GeboFastChatProfileStatusControllerService,
    GeboFastInstallationSetupControllerService,
    GeboFastKnowledgeBaseSetupControllerService,
    GeboFastLlmsSetupControllerService,
    GeboFastVectorStoreSetupControllerService,
    GeboFastWorkFolderSetupControllerService,
    GeboLlmGeneratedResourceControllerService,
    GeboMcpServerAdminControllerService,
    GeboMcpServerUserControllerService,
    GeboModulesConfigControllerService,
    GeboNeo4jModuleSetupControllerService,
    GeboRagChatControllerService,
    GeboTextToSpeechControllerService,
    GeboTranscriptControllerService,
    GeboUserChatUploadsControllerService,
    GeboUserChatsControllerService,
    GeboUserKnowledgeBaseSemanticSearchControllerService,
    GeneratedAdminApiKeyControllerService,
    GeneratedUserApiKeyControllerService,
    GenericOpenAiDecisionModelsConfigurationControllerService,
    GenericOpenAiRankerModelsConfigurationControllerService,
    GenericOpenAiapiChatModelsConfigurationControllerService,
    GenericOpenAiapiEmbeddingModelsConfigurationControllerService,
    GenericOpenAiapiImageModelsConfigurationControllerService,
    GenericOpenAiapiTextToSpeechModelsConfigurationControllerService,
    GenericOpenAiapiTranscriptModelsConfigurationControllerService,
    GenericalPublisherControllerService,
    GitHubBrowsingControllerService,
    GitHubCodeSearchServiceControllerService,
    GitHubDiscussionsSearchServiceControllerService,
    GitHubIssuesSearchServiceControllerService,
    GitHubSystemsControllerService,
    GitSystemsControllerService,
    GlpiBrowsingControllerService,
    GlpiSearchServiceControllerService,
    GlpiSystemsControllerService,
    GoogleDriveBrowsingControllerService,
    GoogleDriveSearchServiceControllerService,
    GoogleDriveSystemsControllerService,
    GoogleSearchConfigurationControllerService,
    GoogleSearchControllerService,
    GoogleVertexChatModelsConfigurationControllerService,
    GoogleVertexEmbeddingModelsConfigurationControllerService,
    GoogleWorkspaceAccessHandshakeControllerService,
    GraphRagConfigurationControllerService,
    HumanInTheLoopRequestsControllerService,
    ImageModelsControllerService,
    IngestionFileTypesLibraryControllerService,
    IntegrationInputControllerService,
    IntegrationSystemsControllerService,
    JinferChatModelsConfigurationControllerService,
    JinferDecisionModelsConfigurationControllerService,
    JinferEmbeddingModelsConfigurationControllerService,
    JinferModelsHubControllerService,
    JinferRankerModelsConfigurationControllerService,
    JinferTextToSpeechModelsConfigurationControllerService,
    JinferTranscriptModelsConfigurationControllerService,
    JiraBrowsingControllerService,
    JiraSearchServiceControllerService,
    JiraSystemsControllerService,
    JobLauncherControllerService,
    JobStatusControllerService,
    KnowledgeBaseControllerService,
    LanguageResourcesControllerService,
    LlmsUsageAdminLevelControllerService,
    LlmsUsageUserLevelControllerService,
    LogViewControllerService,
    McpClientBrowsingControllerService,
    McpClientConfigControllerService,
    McpClientSystemsControllerService,
    MistralAiChatModelsConfigurationControllerService,
    MistralAiEmbeddingModelsConfigurationControllerService,
    NestdaddySearchConfigurationControllerService,
    NetworkOfAgentsConditionEventsControllerService,
    OAuth2AdminControllerService,
    Oauth2ModuleStatusControllerService,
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
    OpenProjectBrowsingControllerService,
    OpenProjectSearchServiceControllerService,
    OpenProjectSystemsControllerService,
    ProjectsControllerService,
    PromptTemplatesControllerService,
    ProviderDealsControllerService,
    RankerModelsControllerService,
    RedmineBrowsingControllerService,
    RedmineSearchServiceControllerService,
    RedmineSystemsControllerService,
    ReindexingFrequencyOptionsControllerService,
    SearxngSearchConfigurationControllerService,
    SecretsControllerService,
    SecurityHeaderDataCompletionControllerService,
    SerpapiSearchConfigurationControllerService,
    SessionControllerService,
    SessionsAdminControllerService,
    SharePointSearchServiceControllerService,
    SharepointBrowsingControllerService,
    SharepointSystemsControllerService,
    SoapServiceConfigControllerService,
    SystemMessagesAdminControllerService,
    SystemMessagesControllerService,
    NotificationsControllerService,
    NotificationsAdminControllerService,
    TavilySearchConfigurationControllerService,
    TextToSpeechModelsControllerService,
    TokenRenewControllerService,
    TranscriptModelsControllerService,
    UiTextResourcesControllerService,
    UploadsBrowsingControllerService,
    UserControllerService,
    UserKnowledgeBaseBrowsingControllerService,
    UserWorkflowsControllerService,
    UsersAdminControllerService,
    UserspaceControllerService,
    UserspaceUploadControllerService,
    WaitingConditionsAdminControllerService,
    WaitingConditionsControllerService,
    WebdavBrowsingControllerService,
    WebdavSystemsControllerService,
    WorkflowStatsAdminLevelControllerService,
    ZammadBrowsingControllerService,
    ZammadSearchServiceControllerService,
    ZammadSystemsControllerService ]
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
