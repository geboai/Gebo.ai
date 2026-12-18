/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

/**
 * This file sets up the routing for the GeboAi Admin feature: one route per section.
 */

import { RouterModule, Routes } from "@angular/router";
import { GeboAiAdminComponent } from "./gebo-ai-admin.component";
import { NgModule } from "@angular/core";
import { GeboAiAdminModule } from "./gebo-ai-admin.module";
import { CommonModule } from "@angular/common";
import { GeboAIAdminAgentsNetworksPageComponent, GeboAIAdminChatProfilesPageComponent, GeboAIAdminCompliancePageComponent, GeboAIAdminDashboardPageComponent, GeboAIAdminKnowledgeBasesPageComponent, GeboAIAdminLlmsPageComponent, GeboAIAdminLogsPageComponent, GeboAIAdminPromptsPageComponent, GeboAIAdminUsersGroupsPageComponent } from "./admin-sections/admin-section-pages.component";
import { GEBO_AI_ADMIN_DEFAULT_SECTION, GEBO_AI_ADMIN_SECTION_PATHS } from "./admin-sections/admin-sections-menu";

const sections = GEBO_AI_ADMIN_SECTION_PATHS;

/**
 * The administration area: GeboAiAdminComponent (the administrator check and the
 * openEntity deep links) holds one route per section; ui/admin alone opens the
 * dashboard, keeping the query parameters of a deep link.
 */
const routes: Routes = [
    {
        path: '',
        component: GeboAiAdminComponent,
        children: [
            { path: '', redirectTo: GEBO_AI_ADMIN_DEFAULT_SECTION, pathMatch: 'full' },
            { path: sections.dashboard, component: GeboAIAdminDashboardPageComponent },
            { path: sections.llms, component: GeboAIAdminLlmsPageComponent },
            { path: sections.usersGroups, component: GeboAIAdminUsersGroupsPageComponent },
            { path: sections.knowledgeBases, component: GeboAIAdminKnowledgeBasesPageComponent },
            { path: sections.chatProfiles, component: GeboAIAdminChatProfilesPageComponent },
            { path: sections.prompts, component: GeboAIAdminPromptsPageComponent },
            { path: sections.agentsNetworks, component: GeboAIAdminAgentsNetworksPageComponent },
            { path: sections.logs, component: GeboAIAdminLogsPageComponent },
            { path: sections.compliance, component: GeboAIAdminCompliancePageComponent }
        ]
    }
];

/**
 * Routing module for the GeboAi Admin feature.
 * This module imports required dependencies and configures child routes
 * for the GeboAi Admin feature area.
 */
@NgModule({
    imports:[CommonModule,GeboAiAdminModule,RouterModule.forChild(routes)]
})
export class GeboAiAdminRoutingModule {

}