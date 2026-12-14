/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */




/**
 * AI generated comments
 * This file defines the main module for the Gebo.ai setup wizards system that guides users through
 * configuring their Gebo.ai installation. It includes multiple setup sections that follow a defined
 * sequence to set up various components of the system, such as user accounts, work directories,
 * vector databases, LLMs, and integrations with external systems.
 */

import { CommonModule } from "@angular/common";
import { NgModule } from "@angular/core";
import { FormsModule, ReactiveFormsModule } from "@angular/forms";

import { LLMSetupWizardComponent } from "./llms-setup-wizard.component";
import { AlwaysTrueStatusService, EditableListboxModule, GEBO_AI_MODULE, GeboAIFieldTranslationContainerModule, ProjectAddContextMenuModule, SetupWizardPanelModule, SetupWizardsSection, VFilesystemSelectorModule, WIZARD_SECTION, WIZARD_SECTION_GROUP, TranslableModule, GeboAIApiKeyModule, GeboAINotificationsModule } from "@Gebo.ai/reusable-ui";
import { LLMSetupWizardService } from "./llms-setup-wizard.service";
import { SetupWizardsComponent } from "./setup-wizards.component";
import { DialogModule } from "@openng/optimus-ui/dialog";
import { RadioButtonModule } from "@openng/optimus-ui/radiobutton";
import { FieldsetModule } from "@openng/optimus-ui/fieldset";
import { PanelModule } from "@openng/optimus-ui/panel";
import { BlockUIModule } from "@openng/optimus-ui/blockui";
import { ToggleButtonModule } from "@openng/optimus-ui/togglebutton";
import { ButtonModule } from "@openng/optimus-ui/button";
import { InputTextModule } from "@openng/optimus-ui/inputtext";
import { TextareaModule } from "@openng/optimus-ui/textarea";

import { TableModule } from '@openng/optimus-ui/table';
import { CheckboxModule } from "@openng/optimus-ui/checkbox";
import { WorkFolderWizardComponent, WorkFolderWizardEnabledService, WorkFolderWizardStatusService } from "./work-folder-wizard.component";
import { SharedFilesystemAlreadySetupService, SharedFilesystemEnabledService, SharedFilesystemWizardComponent } from "./shared-filesystem-wizard.component";
import { KnowledgeBasePresentService, KnowledgeBaseWizardComponent } from "./knowledge-base-wizard.component";
import { GeboAiAdminModule } from "../admin-ui/gebo-ai-admin.module";
import { GeboSetupWizardService } from "./gebo-setup-wizards.service";
import { ChatProfileStatusService, ChatProfileWizardComponent } from "./chat-profile-wizard.component";
import { PaginatorModule } from "@openng/optimus-ui/paginator";
import { UsersWizardComponent } from "./users-wizard.component";
import { ConfluenceInstalledModuleService, ConfluenceWizardComponent, ConfuenceStatusService } from "./confluence-wizard.component";
import { SharepointInstalledModuleService, SharepointStatusService, SharepointWizardComponent } from "./sharepoint-wizard.component";
import { WebdavInstalledModuleService, WebdavStatusService, WebdavWizardComponent } from "./webdav-wizard.component";
import { RedmineInstalledModuleService, RedmineStatusService, RedmineWizardComponent } from "./redmine-wizard.component";
import { GlpiInstalledModuleService, GlpiStatusService, GlpiWizardComponent } from "./glpi-wizard.component";
import { OpenProjectInstalledModuleService, OpenProjectStatusService, OpenProjectWizardComponent } from "./openproject-wizard.component";
import { ZammadInstalledModuleService, ZammadStatusService, ZammadWizardComponent } from "./zammad-wizard.component";
import { GitHubInstalledModuleService, GitHubStatusService, GitHubWizardComponent } from "./github-wizard.component";
import { AwsS3InstalledModuleService, AwsS3StatusService, AwsS3WizardComponent } from "./aws-s3-wizard.component";
import { GoogleWorkspacesInstalledModuleService, GoogleWorkspacesStatusService, GoogleWorkspacesWizardComponent } from "./google-workspace-wizard.component";
import { JiraInstalledModuleService, JiraStatusService, JiraWizardComponent } from "./jira-wizard.component";
import { Oauth2SetupEnabledService, Oauth2SetupWizardService, Oauth2WizardComponent } from "./oauth2-wizard.component";
import { GraphRagStatusService, GraphRagWizardComponent, Neo4jModuleEnabledService } from "./graphrag-wizard.component";
import { AccordionModule } from '@openng/optimus-ui/accordion';
import { GeboAILLMSVendorConfiguration } from "./llms-setup-components/llms-vendor-configuration.component";
import { GeboAILlmsVendorModelTypeConfig } from "./llms-setup-components/llms-vendor-modeltype.component";
import { SelectButtonModule } from '@openng/optimus-ui/selectbutton';
import { TabsModule } from '@openng/optimus-ui/tabs';
import { MultiSelectModule } from '@openng/optimus-ui/multiselect';
import { InputNumberModule } from '@openng/optimus-ui/inputnumber';
import { ChipModule } from '@openng/optimus-ui/chip';
import { MessageModule } from '@openng/optimus-ui/message';
import { PopoverModule } from '@openng/optimus-ui/popover';
import { ProviderDealsWizardComponent } from "./provider-deals/provider-deals-wizard.component";
import { AgenticChatNetworksEnabledService, AgenticChatNetworksWizardComponent } from "./agentic-chat-networks/agentic-chat-networks-wizard.component";
import { NotificationsDefaultWizardComponent } from "./notifications/notifications-default-wizard.component";

import { GeboAIGoogleSearchWizardComponent, GoogleSearcStatusService } from "./google-search-wizard.component";
import { GeboAIWebSearchWizardComponent, WebSearchStatusService } from "./web-search-wizard.component";
import { GeboAIDeepSearchWizardComponent } from "./deep-search-wizard.component";
import { GeboAIRagAutotuneWizardComponent, RagAutotuneStatusService } from "./rag-autotune-wizard.component";
import { GeboAIChatPipelinesToolingWizardComponent } from "./chat-pipelines-tooling-wizard.component";
import { TreeModule } from "@openng/optimus-ui/tree";
import { GeboAIChooseLLMFunctionsModule } from "@Gebo.ai/reusable-ui";
import { GeboAIEasyVendorConfigurationComponent } from "./llms-setup-components/easy-vendor-configuration.component";
import { AgentsNetworksSetupWizardComponent, AgentsNetworksStatusService } from "./agents-networks-setup-wizard.component";
import { McpServerWizardComponent, McpServerWizardStatusService } from "./mcp-server-wizard.component";
import { OpenApiServicesWizardComponent, OpenApiServicesWizardStatusService } from "./openapi-services-wizard.component";
import { SoapServicesWizardComponent, SoapServicesWizardStatusService } from "./soap-services-wizard.component";
import { GeboAIMCPServerWizardComponent, GeboAIMcpServerWizardStatusService } from "./gebo-ai-mcp-server-wizard.component";
import { A2AImportWizardComponent, A2AImportWizardStatusService } from "./a2a-import-wizard.component";
import { A2AExportWizardComponent, A2AExportWizardStatusService } from "./a2a-export-wizard.component";
import { GeneratedAdminApiKeyWizardComponent, GeneratedAdminApiKeyEnabledService } from "./generated-admin-api-key-wizard.component";
import { SelectModule } from '@openng/optimus-ui/select';
import { StepsModule } from '@openng/optimus-ui/steps';
import { LLMSEasySetupWizardComponent } from "./llms-easy-wizard/llms-easy-setup-wizard.component";
import { LLMSEasyIntroStepComponent } from "./llms-easy-wizard/step-intro.component";
import { LLMSEasyProviderStepComponent } from "./llms-easy-wizard/step-provider.component";
import { LLMSEasyModelsStepComponent } from "./llms-easy-wizard/step-models.component";
import { LLMSEasySummaryStepComponent } from "./llms-easy-wizard/step-summary.component";
import { LLMSEasyClassStatusComponent } from "./llms-easy-wizard/class-status.component";
import { DatePickerModule } from '@openng/optimus-ui/datepicker';
import { AI_MODELS_AGENTS_SETUP_GROUP_ID, aiModelsAgentsSetupGroup, ENTERPRISE_INTEGRATIONS_SETUP_GROUP_ID, enterpriseIntegrationsSetupGroup, EXTERNAL_SEARCH_SETUP_GROUP_ID, externalSearchSetupGroup, KNOWLEDGE_CHAT_SETUP_GROUP_ID, knowledgeChatSetupGroup, PLATFORM_SETUP_GROUP_ID, platformSetupGroup, SECURITY_SETUP_GROUP_ID, securitySetupGroup } from "./setup-wizard-groups";
/**
 * Setup section for administrator user account configuration.
 * This is a mandatory section that appears first in the setup sequence.
 * It ensures at least one administrator account is created to manage the Gebo.ai installation.
 */
const adminUserSetupSection: SetupWizardsSection = {
    orderEntry: 1,
    label: "Users & Groups",
    description: "At least an administration account is required to ensure that this gebo.ai installation is properly managed, add other users if necessary",
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: AlwaysTrueStatusService,
    wizardComponent: UsersWizardComponent,
    wizardSectionId: "adminUserSetupSection",
    groupId: SECURITY_SETUP_GROUP_ID,
    mandatory: true
};



/**
 * Setup section for configuring the Gebo.ai work directory.
 * This mandatory section sets up the folder where configurations and working files
 * will be stored, which should be backed up periodically.
 */
const geboWorkDirectorySetupSection: SetupWizardsSection = {
    orderEntry: 3,
    label: "Gebo.ai work directory",
    description: "Configure a work directory, it will be the folder where configurations and all working files of this installation will be stored. It's also a great idea to back it up periodically.",
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: WorkFolderWizardStatusService,
    wizardComponent: WorkFolderWizardComponent,
    wizardSectionId: "geboWorkDirectorySetupSection",
    groupId: PLATFORM_SETUP_GROUP_ID,
    mandatory: true
};



const oauth2SetupSection: SetupWizardsSection = {
    orderEntry: 5,
    label: "Single signon, oauth2 authentication",
    description: "Oauth2 single signon authentication and oauth2 clients configuration",
    enabledService: Oauth2SetupEnabledService,
    setupCompletedService: Oauth2SetupWizardService,
    wizardComponent: Oauth2WizardComponent,
    wizardSectionId: "oauth2SetupSection",
    groupId: SECURITY_SETUP_GROUP_ID
}
/**
 * Setup section for configuring Large Language Models.
 * This mandatory section requires the vector store setup to be completed first.
 * It enables configuration of different LLMs with cloud or local/LAN backend services.
 * At least one chat model and one embedding model must be configured.
 */
const adminLLMSSetupSection: SetupWizardsSection = {
    orderEntry: 6,
    requredStepsIds: [],
    label: "Large language models setup",
    description: "Configure various llms with cloud or local/lan infrastructure backend services, at least one chat model and one embedding model is to be configured to let the software work properly.",
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: LLMSetupWizardService,
    // Guided ("easy") stepper flow. The previous flat easy/expert component
    // (LLMSetupWizardComponent) is left in place, declared but no longer wired to a section.
    wizardComponent: LLMSEasySetupWizardComponent,
    wizardSectionId: "adminLLMSSetupSection",
    groupId: AI_MODELS_AGENTS_SETUP_GROUP_ID,
    mandatory: true
};
/**
 * Setup section of the provider deals: the API keys of each LLM provider grouped
 * by economic conditions, and the prices of the models the configurations running
 * with them pay, used to evaluate the cost of the models' usage.
 */
const providerDealsSetupSection: SetupWizardsSection = {
    orderEntry: 6.5,
    requredStepsIds: [adminLLMSSetupSection.wizardSectionId],
    label: "Provider deals and model prices",
    description: "Group the API keys of each large language models provider into deals and set the prices of their models: they evaluate the cost of the models usage.",
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: AlwaysTrueStatusService,
    wizardComponent: ProviderDealsWizardComponent,
    wizardSectionId: "providerDealsSetupSection",
    groupId: AI_MODELS_AGENTS_SETUP_GROUP_ID,
    mandatory: false
};
const graphRagBaseSetupSection: SetupWizardsSection = {
    orderEntry: 7,
    requredStepsIds: ["adminLLMSSetupSection"],
    label: "Graph rag/Knowledge extraction setup",
    description: "Configure graph rag and knowledge extraction subsystem",
    installedModule: Neo4jModuleEnabledService,
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: GraphRagStatusService,
    wizardComponent: GraphRagWizardComponent,
    wizardSectionId: "graphRagBaseSetupSection",
    groupId: KNOWLEDGE_CHAT_SETUP_GROUP_ID,
    mandatory: false,
    experimental: true
};
/**
 * Setup section for shared filesystem paths.
 * This optional section allows configuring company shared filesystems paths
 * that can be used as sources for RAG document retrieval in knowledge bases.
 */
const sharedFileSystemSetupSection: SetupWizardsSection = {
    orderEntry: 8,
    label: "Shared filesystems paths setup",
    description: "Configure the company shared filesystems paths to be used as retrieval-augmented generation documents area in various knowledge bases",
    enabledService: SharedFilesystemEnabledService,
    setupCompletedService: SharedFilesystemAlreadySetupService,
    wizardComponent: SharedFilesystemWizardComponent,
    wizardSectionId: "sharedFileSystemSetupSection",
    groupId: ENTERPRISE_INTEGRATIONS_SETUP_GROUP_ID,
    mandatory: false
};

/**
 * Setup section for Atlassian Confluence integration.
 * This optional section configures Gebo.ai's connection to Atlassian Confluence cloud
 * or on-premise installations to access their content for RAG.
 */
const atlassianConfluenceSystemSetupSection: SetupWizardsSection = {
    orderEntry: 9,
    label: "Atlassian confluence integration",
    description: "Configure Gebo.ai to access your Atlassian Confluence cloud or on premise installations",
    installedModule: ConfluenceInstalledModuleService,
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: ConfuenceStatusService,
    wizardComponent: ConfluenceWizardComponent,
    wizardSectionId: "atlassianConfluenceSystemSetupSection",
    groupId: ENTERPRISE_INTEGRATIONS_SETUP_GROUP_ID,
    mandatory: false
};

/**
 * Setup section for Atlassian Jira integration.
 * This optional section configures Gebo.ai's connection to Atlassian Jira cloud installations.
 */
const jiraConfluenceSystemSetupSection: SetupWizardsSection = {
    orderEntry: 10,
    label: "Atlassian jira integration",
    description: "Configure Gebo.ai to access your Atlassian jira cloud installations",
    installedModule: JiraInstalledModuleService,
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: JiraStatusService,
    wizardComponent: JiraWizardComponent,
    wizardSectionId: "atlassianJiraSystemSetupSection",
    groupId: ENTERPRISE_INTEGRATIONS_SETUP_GROUP_ID,
    mandatory: false
};

/**
 * Setup section for Microsoft Sharepoint integration.
 * This optional section configures Gebo.ai's connection to Microsoft Sharepoint
 * cloud or on-premise installations.
 */
const microsoftSharepointSystemSetupSection: SetupWizardsSection = {
    orderEntry: 11,
    label: "Microsoft Sharepoint integration",
    description: "Configure Gebo.ai to access your Microsoft Sharepoint cloud or on premise installations",
    installedModule: SharepointInstalledModuleService,
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: SharepointStatusService,
    wizardComponent: SharepointWizardComponent,
    wizardSectionId: "microsoftSharepointSystemSetupSection",
    groupId: ENTERPRISE_INTEGRATIONS_SETUP_GROUP_ID,
    mandatory: false
};

/**
 * Setup section for AWS S3 integration.
 * This optional section configures Gebo.ai's connection to AWS S3 (or S3-compatible)
 * buckets to access their contents.
 */
const awsS3SystemSetupSection: SetupWizardsSection = {
    orderEntry: 11.5,
    label: "AWS S3 integration",
    description: "Configure Gebo.ai to access your AWS S3 (or S3-compatible) buckets contents",
    installedModule: AwsS3InstalledModuleService,
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: AwsS3StatusService,
    wizardComponent: AwsS3WizardComponent,
    wizardSectionId: "awsS3SystemSetupSection",
    groupId: ENTERPRISE_INTEGRATIONS_SETUP_GROUP_ID,
    mandatory: false
};

/**
 * Setup section for Google Drive/Workspaces integration.
 * This optional section configures Gebo.ai's connection to Google cloud Drive/Workspaces
 * to access team data.
 */
const googleDriveWorkspacesSystemSetupSection: SetupWizardsSection = {
    orderEntry: 12,
    label: "Google Drive/Workspaces integration",
    description: "Configure Gebo.ai to access your Google cloud Drive/Workspaces team data",
    installedModule: GoogleWorkspacesInstalledModuleService,
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: GoogleWorkspacesStatusService,
    wizardComponent: GoogleWorkspacesWizardComponent,
    wizardSectionId: "googleDriveWorkspacesSystemSetupSection",
    groupId: ENTERPRISE_INTEGRATIONS_SETUP_GROUP_ID,
    mandatory: false
};

const webdavSystemSetupSection: SetupWizardsSection = {
    orderEntry: 12.5,
    label: "WebDAV integration",
    description: "WebDAV compatible servers: Nextcloud, ownCloud, OpenCloud, Pydio Cells, Seafile/SeafDAV, ONLYOFFICE Workspace, Synology DSM WebDAV Server ...",
    installedModule: WebdavInstalledModuleService,
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: WebdavStatusService,
    wizardComponent: WebdavWizardComponent,
    wizardSectionId: "webdavSystemSetupSection",
    groupId: ENTERPRISE_INTEGRATIONS_SETUP_GROUP_ID,
    mandatory: false
};

const redmineSystemSetupSection: SetupWizardsSection = {
    orderEntry: 12.6,
    label: "Redmine integration",
    description: "Redmine projects: issues with their notes and attachments, wiki pages and files",
    installedModule: RedmineInstalledModuleService,
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: RedmineStatusService,
    wizardComponent: RedmineWizardComponent,
    wizardSectionId: "redmineSystemSetupSection",
    groupId: ENTERPRISE_INTEGRATIONS_SETUP_GROUP_ID,
    mandatory: false
};

const glpiSystemSetupSection: SetupWizardsSection = {
    orderEntry: 12.7,
    label: "GLPI integration",
    description: "GLPI service management: helpdesk tickets with their follow-ups, tasks, solutions and documents, and knowledge base articles",
    installedModule: GlpiInstalledModuleService,
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: GlpiStatusService,
    wizardComponent: GlpiWizardComponent,
    wizardSectionId: "glpiSystemSetupSection",
    groupId: ENTERPRISE_INTEGRATIONS_SETUP_GROUP_ID,
    mandatory: false
};

const openProjectSystemSetupSection: SetupWizardsSection = {
    orderEntry: 12.8,
    label: "OpenProject integration",
    description: "OpenProject projects: work packages with their activity, relations and attachments, documents, meetings and news",
    installedModule: OpenProjectInstalledModuleService,
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: OpenProjectStatusService,
    wizardComponent: OpenProjectWizardComponent,
    wizardSectionId: "openProjectSystemSetupSection",
    groupId: ENTERPRISE_INTEGRATIONS_SETUP_GROUP_ID,
    mandatory: false
};

const zammadSystemSetupSection: SetupWizardsSection = {
    orderEntry: 12.9,
    label: "Zammad integration",
    description: "Zammad helpdesk: the tickets of the chosen groups with their conversations and attachments, and the knowledge base answers",
    installedModule: ZammadInstalledModuleService,
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: ZammadStatusService,
    wizardComponent: ZammadWizardComponent,
    wizardSectionId: "zammadSystemSetupSection",
    groupId: ENTERPRISE_INTEGRATIONS_SETUP_GROUP_ID,
    mandatory: false
};

const githubSystemSetupSection: SetupWizardsSection = {
    orderEntry: 12.95,
    label: "GitHub integration",
    description: "GitHub and GitHub Enterprise Server: the sources, issues, pull requests, discussions, releases, action logs and projects of the chosen owners and repositories",
    installedModule: GitHubInstalledModuleService,
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: GitHubStatusService,
    wizardComponent: GitHubWizardComponent,
    wizardSectionId: "githubSystemSetupSection",
    groupId: ENTERPRISE_INTEGRATIONS_SETUP_GROUP_ID,
    mandatory: false
};

/**
 * Setup section for knowledge base configuration.
 * This optional section requires work directory, vector store, and LLMs to be configured first.
 * It guides users to create at least one knowledge base for RAG services.
 */
const firstKnowledgeBaseSetupSection: SetupWizardsSection = {
    orderEntry: 13,
    requredStepsIds: ["geboWorkDirectorySetupSection", "adminLLMSSetupSection"],
    label: "Configure at least a knowledge base",
    description: "Configure at least a knowledge base to let your users enjoy the retrieval-augmented generation services of Gebo.ai",

    enabledService: AlwaysTrueStatusService,
    setupCompletedService: KnowledgeBasePresentService,
    wizardComponent: KnowledgeBaseWizardComponent,
    wizardSectionId: "firstKnowledgeBaseSetupSection",
    groupId: KNOWLEDGE_CHAT_SETUP_GROUP_ID,
    mandatory: false
};

/**
 * Setup section for RAG chat profile configuration.
 * This optional section requires knowledge base, work directory, vector store, and LLMs to be set up first.
 * It guides users to create at least one retrieve-augmented-generation (RAG) chat profile.
 */
const firstChatProfileBaseSetupSection: SetupWizardsSection = {
    orderEntry: 14,
    requredStepsIds: ["firstKnowledgeBaseSetupSection", "geboWorkDirectorySetupSection", "adminLLMSSetupSection"],
    label: "Configure at least a \"R.A.G.\" chat profile",
    description: "Configure at least a retrieval-augmented chat profile for your users based on one of your configured knowledge bases",
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: ChatProfileStatusService,
    wizardComponent: ChatProfileWizardComponent,
    wizardSectionId: "firstChatProfileBaseSetupSection",
    groupId: KNOWLEDGE_CHAT_SETUP_GROUP_ID,
    mandatory: false
};
const ragAutotuneSetupSection: SetupWizardsSection = {
    orderEntry: 15,
    requredStepsIds: [],
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: RagAutotuneStatusService,
    label: "R.a.g. autotune",
    description: "Automatic retrieval-augmented generation parameters tuning",
    wizardComponent: GeboAIRagAutotuneWizardComponent,
    wizardSectionId: "ragAutotuneSetupSection",
    groupId: KNOWLEDGE_CHAT_SETUP_GROUP_ID,
    mandatory: false
};

/** The tools of the steps of the chat pipelines: optional, a step with none calls none. */
const chatPipelinesToolingSetupSection: SetupWizardsSection = {
    orderEntry: 15.5,
    requredStepsIds: [],
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: AlwaysTrueStatusService,
    label: "Chat pipeline configurations",
    description: "The tools the models of each step of the chat pipelines can call",
    wizardComponent: GeboAIChatPipelinesToolingWizardComponent,
    wizardSectionId: "chatPipelinesToolingSetupSection",
    groupId: KNOWLEDGE_CHAT_SETUP_GROUP_ID,
    mandatory: false
};

const webSearchApiSetupSection: SetupWizardsSection = {
    orderEntry: 16,
    requredStepsIds: [],
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: WebSearchStatusService,
    label: "Configure web search",
    description: "Choose and configure one web search provider (Google, Tavily, Brave or SearXNG) for AI web searches",
    wizardComponent: GeboAIWebSearchWizardComponent,
    wizardSectionId: "webSearchApiSetupSection",
    groupId: EXTERNAL_SEARCH_SETUP_GROUP_ID,
    mandatory: false
};
const deepSearchApiSetupSection: SetupWizardsSection = {
    orderEntry: 17,
    requredStepsIds: [],
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: AlwaysTrueStatusService,
    label: "Configure Deep search",
    description: "Configure Deep search parameters",
    wizardComponent: GeboAIDeepSearchWizardComponent,
    wizardSectionId: "deepSearchApiSetupSection",
    groupId: EXTERNAL_SEARCH_SETUP_GROUP_ID,
    mandatory: false
};

/**
 * The networks of agents, listed like in the administration: an agent works only
 * within the network it takes part in, so the agents are configured from there.
 */
const agentsNetworksSetupSection: SetupWizardsSection = {
    orderEntry: 18,
    requredStepsIds: [adminLLMSSetupSection.wizardSectionId],
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: AgentsNetworksStatusService,
    label: "Agents/Networks of agents",
    description: "Configure the networks of agents and their agents; copy a system network to have one of your own",
    wizardComponent: AgentsNetworksSetupWizardComponent,
    wizardSectionId: "agentsNetworksSetupSection",
    groupId: AI_MODELS_AGENTS_SETUP_GROUP_ID,
    mandatory: false

};

/**
 * The networks of agents the chats are handed to, per chat pipeline type, as a system
 * default overriding the application configuration.
 */
const agenticChatNetworksSetupSection: SetupWizardsSection = {
    orderEntry: 18.5,
    requredStepsIds: [adminLLMSSetupSection.wizardSectionId],
    enabledService: AgenticChatNetworksEnabledService,
    setupCompletedService: AlwaysTrueStatusService,
    label: "Agentic chat networks",
    description: "Choose the network of agents the chats with knowledge bases and the free chats are handed to.",
    wizardComponent: AgenticChatNetworksWizardComponent,
    wizardSectionId: "agenticChatNetworksSetupSection",
    groupId: AI_MODELS_AGENTS_SETUP_GROUP_ID,
    mandatory: false
};

/** How the people who did not choose are notified: in the platform only, or by e-mail too. */
const notificationsDefaultSetupSection: SetupWizardsSection = {
    orderEntry: 3.5,
    requredStepsIds: [],
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: AlwaysTrueStatusService,
    label: "Notifications",
    description: "Choose how the people who did not choose on their own page are notified: in the platform only, or by e-mail too.",
    wizardComponent: NotificationsDefaultWizardComponent,
    wizardSectionId: "notificationsDefaultSetupSection",
    groupId: PLATFORM_SETUP_GROUP_ID,
    mandatory: false
};

const mcpServerSetupSection: SetupWizardsSection = {
    orderEntry: 19,
    requredStepsIds: [],
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: McpServerWizardStatusService,
    label: "Configure MCP Servers",
    description: "Configure Model Context Protocol (MCP) servers to extend the AI's tools, resources, and prompts.",
    wizardComponent: McpServerWizardComponent,
    wizardSectionId: "mcpServerSetupSection",
    groupId: AI_MODELS_AGENTS_SETUP_GROUP_ID,
    mandatory: false
};

const openApiServicesSetupSection: SetupWizardsSection = {
    orderEntry: 19.2,
    requredStepsIds: [],
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: OpenApiServicesWizardStatusService,
    label: "Configure Web Services",
    description: "Register web services from their OpenAPI description and select which of their operations are tools of the agents.",
    wizardComponent: OpenApiServicesWizardComponent,
    wizardSectionId: "openApiServicesSetupSection",
    groupId: AI_MODELS_AGENTS_SETUP_GROUP_ID,
    mandatory: false
};

const soapServicesSetupSection: SetupWizardsSection = {
    orderEntry: 19.3,
    requredStepsIds: [],
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: SoapServicesWizardStatusService,
    label: "Configure SOAP Web Services",
    description: "Register SOAP web services from their WSDL and select which of their operations are tools of the agents.",
    wizardComponent: SoapServicesWizardComponent,
    wizardSectionId: "soapServicesSetupSection",
    groupId: AI_MODELS_AGENTS_SETUP_GROUP_ID,
    mandatory: false
};

const geboMcpServerSetupSection: SetupWizardsSection = {
    orderEntry: 19.5,
    requredStepsIds: [],
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: GeboAIMcpServerWizardStatusService,
    label: "Configure Exposed MCP Servers",
    description: "Configure local MCP servers to expose tools, resources, and prompts from your Gebo installation.",
    wizardComponent: GeboAIMCPServerWizardComponent,
    wizardSectionId: "geboMcpServerSetupSection",
    groupId: AI_MODELS_AGENTS_SETUP_GROUP_ID,
    mandatory: false
};

const a2aImportSetupSection: SetupWizardsSection = {
    orderEntry: 19.6,
    requredStepsIds: [],
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: A2AImportWizardStatusService,
    label: "Import external A2A agents",
    description: "Register external Agent2Agent (A2A) agents so they can be used as participants in your networks of agents.",
    wizardComponent: A2AImportWizardComponent,
    wizardSectionId: "a2aImportSetupSection",
    groupId: AI_MODELS_AGENTS_SETUP_GROUP_ID,
    mandatory: false
};

const a2aExportSetupSection: SetupWizardsSection = {
    orderEntry: 19.7,
    requredStepsIds: [],
    enabledService: AlwaysTrueStatusService,
    setupCompletedService: A2AExportWizardStatusService,
    label: "Expose Gebo agents over A2A",
    description: "Publish your Gebo agents and networks of agents as opaque Agent2Agent (A2A) agents callable by external clients.",
    wizardComponent: A2AExportWizardComponent,
    wizardSectionId: "a2aExportSetupSection",
    groupId: AI_MODELS_AGENTS_SETUP_GROUP_ID,
    mandatory: false
};

const generatedAdminApiKeySetupSection: SetupWizardsSection = {
    orderEntry: 20,
    requredStepsIds: [],
    enabledService: GeneratedAdminApiKeyEnabledService,
    setupCompletedService: AlwaysTrueStatusService,
    label: "Configure Administrative API Keys",
    description: "Generate and manage API keys for system automation or MCP integrations.",
    wizardComponent: GeneratedAdminApiKeyWizardComponent,
    wizardSectionId: "generatedAdminApiKeySetupSection",
    groupId: SECURITY_SETUP_GROUP_ID,
    mandatory: false
};

/**
 * @NgModule for Gebo.ai setup wizards
 * This module bundles all the setup wizard components, services, and dependencies.
 * It provides a structured approach to setting up the Gebo.ai application through
 * multiple sequential wizard sections that guide users through the configuration process.
 * Each wizard section is registered with the WIZARD_SECTION injection token.
 */
@NgModule({
    imports: [TreeModule, GeboAIChooseLLMFunctionsModule, PopoverModule, CommonModule, ReactiveFormsModule, FormsModule, SetupWizardPanelModule, DialogModule, EditableListboxModule, RadioButtonModule, FieldsetModule, PanelModule, BlockUIModule, ToggleButtonModule, ButtonModule, InputTextModule, GeboAINotificationsModule, TableModule, CheckboxModule, VFilesystemSelectorModule, ProjectAddContextMenuModule, GeboAiAdminModule, PaginatorModule, TextareaModule, GeboAIFieldTranslationContainerModule, AccordionModule, TranslableModule, SelectButtonModule, TabsModule, GeboAIApiKeyModule, GeboAINotificationsModule, SelectModule, DatePickerModule, StepsModule, MultiSelectModule, InputNumberModule, ChipModule, MessageModule],
    declarations: [NotificationsDefaultWizardComponent, LLMSetupWizardComponent, LLMSEasySetupWizardComponent, LLMSEasyIntroStepComponent, LLMSEasyProviderStepComponent, LLMSEasyModelsStepComponent, LLMSEasySummaryStepComponent, LLMSEasyClassStatusComponent, SetupWizardsComponent, WorkFolderWizardComponent, SharedFilesystemWizardComponent, KnowledgeBaseWizardComponent, ChatProfileWizardComponent, UsersWizardComponent, ConfluenceWizardComponent, SharepointWizardComponent, WebdavWizardComponent, RedmineWizardComponent, GlpiWizardComponent, OpenProjectWizardComponent, ZammadWizardComponent, GitHubWizardComponent, AwsS3WizardComponent, GoogleWorkspacesWizardComponent, JiraWizardComponent, Oauth2WizardComponent, GraphRagWizardComponent, GeboAILLMSVendorConfiguration, GeboAILlmsVendorModelTypeConfig, GeboAIGoogleSearchWizardComponent, GeboAIWebSearchWizardComponent, GeboAIDeepSearchWizardComponent, GeboAIRagAutotuneWizardComponent, GeboAIChatPipelinesToolingWizardComponent, GeboAIEasyVendorConfigurationComponent, AgentsNetworksSetupWizardComponent, McpServerWizardComponent, OpenApiServicesWizardComponent, SoapServicesWizardComponent, GeboAIMCPServerWizardComponent, A2AImportWizardComponent, A2AExportWizardComponent, GeneratedAdminApiKeyWizardComponent, ProviderDealsWizardComponent, AgenticChatNetworksWizardComponent],
    exports: [SetupWizardsComponent],
    providers: [
        Oauth2SetupWizardService,
        Oauth2SetupEnabledService,
        LLMSetupWizardService,
        WorkFolderWizardEnabledService,
        AgenticChatNetworksEnabledService,
        WorkFolderWizardStatusService,
        SharedFilesystemEnabledService,
        SharedFilesystemAlreadySetupService,
        KnowledgeBasePresentService,
        ConfuenceStatusService,
        GeboSetupWizardService,
        ChatProfileStatusService,
        SharepointStatusService,
        WebdavStatusService,
        RedmineStatusService,
        GlpiStatusService,
        OpenProjectStatusService,
        ZammadStatusService,
        GitHubStatusService,
        AwsS3StatusService,
        GoogleWorkspacesStatusService,
        ConfluenceInstalledModuleService,
        SharepointInstalledModuleService,
        WebdavInstalledModuleService,
        RedmineInstalledModuleService,
        GlpiInstalledModuleService,
        OpenProjectInstalledModuleService,
        ZammadInstalledModuleService,
        GitHubInstalledModuleService,
        AwsS3InstalledModuleService,
        GoogleWorkspacesInstalledModuleService,
        JiraInstalledModuleService,
        JiraStatusService,
        GraphRagStatusService,
        Neo4jModuleEnabledService,
        GoogleSearcStatusService,
        WebSearchStatusService,
        RagAutotuneStatusService,
        AgentsNetworksStatusService,
        McpServerWizardStatusService,
        OpenApiServicesWizardStatusService,
        SoapServicesWizardStatusService,
        GeboAIMcpServerWizardStatusService,
        A2AImportWizardStatusService,
        A2AExportWizardStatusService,
        GeneratedAdminApiKeyEnabledService,
        { provide: WIZARD_SECTION, useValue: adminUserSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: geboWorkDirectorySetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: oauth2SetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: adminLLMSSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: providerDealsSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: graphRagBaseSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: sharedFileSystemSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: atlassianConfluenceSystemSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: jiraConfluenceSystemSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: microsoftSharepointSystemSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: awsS3SystemSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: googleDriveWorkspacesSystemSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: webdavSystemSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: redmineSystemSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: glpiSystemSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: openProjectSystemSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: zammadSystemSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: githubSystemSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: firstKnowledgeBaseSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: firstChatProfileBaseSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: ragAutotuneSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: chatPipelinesToolingSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: webSearchApiSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: deepSearchApiSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: agentsNetworksSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: agenticChatNetworksSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: notificationsDefaultSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: mcpServerSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: openApiServicesSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: soapServicesSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: geboMcpServerSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: a2aImportSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: a2aExportSetupSection, multi: true },
        { provide: WIZARD_SECTION, useValue: generatedAdminApiKeySetupSection, multi: true },
        { provide: WIZARD_SECTION_GROUP, useValue: platformSetupGroup, multi: true },
        { provide: WIZARD_SECTION_GROUP, useValue: aiModelsAgentsSetupGroup, multi: true },
        { provide: WIZARD_SECTION_GROUP, useValue: securitySetupGroup, multi: true },
        { provide: WIZARD_SECTION_GROUP, useValue: enterpriseIntegrationsSetupGroup, multi: true },
        { provide: WIZARD_SECTION_GROUP, useValue: knowledgeChatSetupGroup, multi: true },
        { provide: WIZARD_SECTION_GROUP, useValue: externalSearchSetupGroup, multi: true },
        { provide: GEBO_AI_MODULE, useValue: "GeboSetupWizardsModule", multi: false }]


})
export class GeboSetupWizardsModule {

}