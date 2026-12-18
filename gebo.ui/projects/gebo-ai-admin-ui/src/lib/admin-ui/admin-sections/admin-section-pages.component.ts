/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

/**
 * The sections of the administration area, one route each under ui/admin (they were
 * the tabs of the admin page). Every section shows its panel in a p-panel titled like
 * the tab it was, and is declared in GeboAiAdminModule, so the panels inside find the
 * same providers they had in the tabs. The entity editors are opened by the desktop
 * through the tokens of the root injector: nothing here provides them.
 */
import { ChangeDetectionStrategy, Component } from "@angular/core";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "@Gebo.ai/reusable-ui";

/** The multilanguage module id of the administration sections. */
export const GEBO_AI_ADMIN_SECTIONS_MODULE = "GeboAIAdminSectionsModule";

/** The multilanguage providers of one section: its module and its own field host. */
const sectionProviders = (componentName: string) => [
    { provide: GEBO_AI_MODULE, useValue: GEBO_AI_ADMIN_SECTIONS_MODULE, multi: false },
    { provide: GEBO_AI_FIELD_HOST, multi: false, useValue: fieldHostComponentName(componentName) }
];

/** The "Dashboard" section of the administration area. */
@Component({
    selector: "gebo-ai-admin-dashboard-page",
    templateUrl: "admin-dashboard-page.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: sectionProviders("GeboAIAdminDashboardPageComponent")
})
export class GeboAIAdminDashboardPageComponent {
}

/** The "LLMs configurations" section of the administration area. */
@Component({
    selector: "gebo-ai-admin-llms-page",
    templateUrl: "admin-llms-page.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: sectionProviders("GeboAIAdminLlmsPageComponent")
})
export class GeboAIAdminLlmsPageComponent {
}

/** The "Users and groups" section of the administration area. */
@Component({
    selector: "gebo-ai-admin-users-groups-page",
    templateUrl: "admin-users-groups-page.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: sectionProviders("GeboAIAdminUsersGroupsPageComponent")
})
export class GeboAIAdminUsersGroupsPageComponent {
}

/** The "Knowledge bases & projects" section of the administration area. */
@Component({
    selector: "gebo-ai-admin-knowledge-bases-page",
    templateUrl: "admin-knowledge-bases-page.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: sectionProviders("GeboAIAdminKnowledgeBasesPageComponent")
})
export class GeboAIAdminKnowledgeBasesPageComponent {
}

/** The "Rag chat profiles" section of the administration area. */
@Component({
    selector: "gebo-ai-admin-chat-profiles-page",
    templateUrl: "admin-chat-profiles-page.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: sectionProviders("GeboAIAdminChatProfilesPageComponent")
})
export class GeboAIAdminChatProfilesPageComponent {
}

/** The "Prompts" section of the administration area. */
@Component({
    selector: "gebo-ai-admin-prompts-page",
    templateUrl: "admin-prompts-page.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: sectionProviders("GeboAIAdminPromptsPageComponent")
})
export class GeboAIAdminPromptsPageComponent {
}

/** The "Agents/Networks of agents" section of the administration area. */
@Component({
    selector: "gebo-ai-admin-agents-networks-page",
    templateUrl: "admin-agents-networks-page.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: sectionProviders("GeboAIAdminAgentsNetworksPageComponent")
})
export class GeboAIAdminAgentsNetworksPageComponent {
}

/** The "Logs" section of the administration area. */
@Component({
    selector: "gebo-ai-admin-logs-page",
    templateUrl: "admin-logs-page.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: sectionProviders("GeboAIAdminLogsPageComponent")
})
export class GeboAIAdminLogsPageComponent {
}

/** The "Compliance" section of the administration area. */
@Component({
    selector: "gebo-ai-admin-compliance-page",
    templateUrl: "admin-compliance-page.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: sectionProviders("GeboAIAdminCompliancePageComponent")
})
export class GeboAIAdminCompliancePageComponent {
}
